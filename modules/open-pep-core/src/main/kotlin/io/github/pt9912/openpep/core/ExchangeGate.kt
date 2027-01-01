package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.adapterapi.ExchangeClosedException
import io.github.pt9912.openpep.adapterapi.ReleasedExchange
import io.github.pt9912.openpep.api.Exchange
import io.github.pt9912.openpep.domain.Attribute
import io.github.pt9912.openpep.domain.Validity

/**
 * Sperre zwischen Aufrufer und Ziel. Zusage: Ein Abschnitt passiert nur, wenn die Freigabe beim Aufruf gilt, unabhängig
 * davon, ob der Zieladapter mitwirkt; einmal geschlossen, bleibt sie es. Vollständig ist eine Antwort nur, wenn jede
 * Übergabe gelang. Grenze: Einen Aufruf, der beim Ende schon im [Exchange] läuft, löst erst [Exchange.close].
 */
internal class ExchangeGate(
    private val exchange: Exchange,
    private val validity: Validity,
    private val clock: AccessClock,
) : ReleasedExchange {
    private enum class Response { NONE, BEGUN, COMPLETED, FAILED }

    private val lock = Any()
    private var closed = false
    private var response = Response.NONE

    /** Die Freigabe endete, während der Zieladapter noch übertrug. */
    var expired: Boolean = false
        get() = synchronized(lock) { field }
        private set

    override fun receive(): ByteArray? {
        pass()
        val chunk = handOver { exchange.receive() }
        pass()
        return chunk
    }

    override fun respond(status: String, metadata: List<Attribute>) {
        pass()
        synchronized(lock) {
            check(response == Response.NONE) { "Die Antwort hat schon begonnen" }
            response = Response.BEGUN
        }
        handOver { exchange.respond(status, metadata) }
    }

    override fun send(chunk: ByteArray) {
        pass()
        requireBegun()
        handOver { exchange.send(chunk) }
    }

    override fun complete(trailers: List<Attribute>) {
        pass()
        requireBegun()
        handOver { exchange.complete(trailers) }
        synchronized(lock) { if (!closed && response == Response.BEGUN) response = Response.COMPLETED }
    }

    /** Schließt endgültig; wahr, wenn die Antwort bis dahin vollständig übergeben ist. */
    fun close(): Boolean = synchronized(lock) {
        closed = true
        response == Response.COMPLETED
    }

    private fun pass() {
        val valid = runCatching { validity.covers(clock.now()) }.getOrDefault(false)
        synchronized(lock) {
            if (!closed && !valid) {
                closed = true
                expired = true
            }
            if (closed) throw ExchangeClosedException()
        }
    }

    private fun requireBegun() = synchronized(lock) {
        check(response == Response.BEGUN) { "Die Antwort hat nicht begonnen oder ist beendet" }
    }

    private fun <T> handOver(block: () -> T): T = runCatching(block).getOrElse {
        synchronized(lock) { if (response != Response.COMPLETED) response = Response.FAILED }
        throw it
    }
}
