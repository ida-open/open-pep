package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.adapterapi.RunningAccess
import io.github.pt9912.openpep.api.Exchange
import io.github.pt9912.openpep.domain.AccessEnd
import io.github.pt9912.openpep.domain.Release
import java.time.Duration

/**
 * Ein weitergeleiteter Zugriff. Der Zieladapter arbeitet im Thread des Aufrufers; ein Wächter beendet den Zugriff mit
 * der Freigabe.
 *
 * Zusage: Datenweg sperren, Beendigung anfordern, Aufrufer trennen und [onEnd] hängen nicht davon ab, dass ein Adapter
 * zurückkehrt; [onEnd] läuft genau einmal. Grenze: [run] kehrt erst zurück, wenn der Zieladapter zurückkehrt. Lässt
 * sich am Ende kein Helfer starten, laufen `terminate` und `close` im eigenen Thread, und ein blockierender Adapter
 * hält das Ende auf.
 */
internal class ForwardedAccess<R : Any>(
    private val service: AccessService,
    private val exchange: Exchange,
    private val release: Release,
    private val clock: AccessClock,
    private val onInterrupt: () -> Unit,
    private val onEnd: (AccessEnd) -> R,
) {
    private val gate = ExchangeGate(exchange, release.validity, clock)
    private val lock = Any()
    private var begun = false
    private var ending = false
    private var terminating = false

    @Volatile
    private var running: RunningAccess? = null

    @Volatile
    private var result: R? = null

    /** Startet den Wächter; gehört vor [run], damit kein Zugriff ohne ihn beginnt. */
    fun startGuard(): Thread = service.startThread(::guard)

    /**
     * Prüft die Gültigkeit als Letztes vor [run]. Falsch heißt: Die Freigabe ist vorher abgelaufen. Dann wie bei einer
     * Ausnahme der Zeitquelle sind weder Ziel noch [Exchange] berührt, und der Wächter ist beendet.
     */
    fun begin(guard: Thread): Boolean {
        try {
            val valid = release.validity.covers(clock.now())
            synchronized(lock) { begun = valid && !ending }
            return begun
        } finally {
            if (!begun) guard.interrupt()
        }
    }

    /** Eine Unterbrechung des Aufrufers beendet das Warten auf das Ziel und geht an [onInterrupt]. */
    fun run(guard: Thread): R {
        runCatching {
            running = service.targets.forward(release, gate)
            // Endete die Freigabe schon waehrend forward, kannte der Waechter den laufenden Zugriff noch nicht.
            if (isEnding()) terminate() else running?.awaitEnd()
        }.onFailure { if (it is InterruptedException) onInterrupt() }
        if (Thread.interrupted()) onInterrupt()
        if (claim()) {
            guard.interrupt()
            end(expired = gate.expired, returned = true)
        } else {
            join(guard)
        }
        return checkNotNull(result)
    }

    private fun guard() {
        try {
            while (true) {
                val rest = runCatching { Duration.between(clock.now(), release.validity.until) }
                    .getOrDefault(Duration.ZERO)
                if (rest <= Duration.ZERO) break
                Thread.sleep(minOf(rest, service.tick))
            }
        } catch (_: InterruptedException) {
            return
        }
        if (claim()) end(expired = true, returned = false)
    }

    /** [returned]: Der Zieladapter ist zurückgekehrt; sonst wird er auch nach vollständiger Antwort beendet. */
    private fun end(expired: Boolean, returned: Boolean) {
        val completed = gate.close()
        val disconnected = detached { exchange.close() }
        val terminated = !(completed && returned) && terminate()
        disconnected()
        result = onEnd(
            when {
                completed -> AccessEnd.COMPLETED
                expired && terminated -> AccessEnd.TERMINATION_REQUESTED
                else -> AccessEnd.UNKNOWN
            },
        )
    }

    private fun terminate(): Boolean {
        val access = running ?: return false
        if (synchronized(lock) { terminating.also { terminating = true } }) return false
        return detached { access.terminate() }()
    }

    /** Führt [block] in einem Helfer aus. Das Ergebnis wartet darauf höchstens [ADAPTER_LIMIT]; wahr heißt gelungen. */
    private fun detached(block: () -> Unit): () -> Boolean {
        var done = false
        val work = { runCatching(block).onSuccess { done = true } }
        val helper = runCatching { service.startThread { work() } }.getOrElse {
            work().onFailure { if (it is InterruptedException) onInterrupt() }
            return { done }
        }
        return { join(helper, ADAPTER_LIMIT) && done }
    }

    /** Wartet auch nach einer Unterbrechung weiter; falsch, wenn [thread] nach [limit] noch läuft. */
    private fun join(thread: Thread, limit: Duration? = null): Boolean {
        val begin = System.nanoTime()
        while (true) {
            try {
                if (limit == null) {
                    thread.join()
                    return true
                }
                return thread.join(limit.minusNanos(System.nanoTime() - begin))
            } catch (_: InterruptedException) {
                onInterrupt()
            }
        }
    }

    private fun isEnding(): Boolean = synchronized(lock) { ending }

    /** Übernimmt das Ende für genau einen Thread; vor [begin] gibt es nichts zu beenden. */
    private fun claim(): Boolean = synchronized(lock) { !ending.also { ending = true } && begun }

    private companion object {
        /** So lange wartet das Ende höchstens auf `terminate` und auf `close`. */
        val ADAPTER_LIMIT: Duration = Duration.ofSeconds(1)
    }
}
