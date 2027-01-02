package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.adapterapi.DecisionPort
import io.github.pt9912.openpep.adapterapi.EvidencePort
import io.github.pt9912.openpep.adapterapi.ExchangeClosedException
import io.github.pt9912.openpep.adapterapi.ReleasedExchange
import io.github.pt9912.openpep.adapterapi.RunningAccess
import io.github.pt9912.openpep.adapterapi.TargetPort
import io.github.pt9912.openpep.adapterapi.TimePort
import io.github.pt9912.openpep.adapterapi.TrustAnchorPort
import io.github.pt9912.openpep.api.AccessPort
import io.github.pt9912.openpep.api.AccessRequest
import io.github.pt9912.openpep.api.AccessResult
import io.github.pt9912.openpep.api.Exchange
import io.github.pt9912.openpep.domain.AccessEnd
import io.github.pt9912.openpep.domain.Action
import io.github.pt9912.openpep.domain.Attribute
import io.github.pt9912.openpep.domain.Call
import io.github.pt9912.openpep.domain.Credential
import io.github.pt9912.openpep.domain.Decision
import io.github.pt9912.openpep.domain.DecisionRequest
import io.github.pt9912.openpep.domain.DenialReason
import io.github.pt9912.openpep.domain.Evidence
import io.github.pt9912.openpep.domain.Issuer
import io.github.pt9912.openpep.domain.Principal
import io.github.pt9912.openpep.domain.ProtectionScope
import io.github.pt9912.openpep.domain.ProtectionScopes
import io.github.pt9912.openpep.domain.Release
import io.github.pt9912.openpep.domain.Resource
import io.github.pt9912.openpep.domain.Route
import io.github.pt9912.openpep.domain.ScopeId
import io.github.pt9912.openpep.domain.SecurityContext
import io.github.pt9912.openpep.domain.SignatureAlgorithm.ES256
import io.github.pt9912.openpep.domain.TargetId
import io.github.pt9912.openpep.domain.TokenType
import io.github.pt9912.openpep.domain.TrustedIssuer
import io.github.pt9912.openpep.domain.TrustedIssuers
import io.github.pt9912.openpep.domain.TrustedKeys
import io.github.pt9912.openpep.domain.Validity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import java.time.Duration
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch

/**
 * Durchlauf ohne Server und Netz; jeder Testadapter steht für einen Port, die Zeit ist gestellt. Die Zeitgrenze läuft
 * in einem eigenen Thread, weil das Ende eines Zugriffs eine Unterbrechung übersteht.
 */
@Timeout(10, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class AccessTest {
    private val start = Instant.parse("2027-01-01T12:00:00Z")
    private val end = start.plusSeconds(60)
    private val call = Call("api.example", "GET", listOf("orders", "1"), metadata = listOf(Attribute("x", "1")))

    @Volatile
    private var now: () -> Instant = { start }

    @Volatile
    private var elapsed: Duration = Duration.ZERO

    @Volatile
    private var threads = Int.MAX_VALUE
    private var onThread: (Thread) -> Thread = { it }
    private var authenticate: (Credential) -> SecurityContext? = { context(end) }
    private var decide: (DecisionRequest) -> Decision = { Decision.Permit(it, Validity(end)) }
    private var record: (Evidence) -> Unit = {}
    private var target: (ReleasedExchange) -> RunningAccess = { answer(it) }

    private val evidence = CopyOnWriteArrayList<Evidence>()
    private val releases = CopyOnWriteArrayList<Release>()
    private val terminated = CopyOnWriteArrayList<Unit>()
    private val caller = Caller()

    private fun context(until: Instant) = SecurityContext(Principal(Issuer("i"), "p"), null, Validity(until))

    private fun scopes(vararg paths: List<String>) = ProtectionScopes(
        listOf(
            ProtectionScope(
                ScopeId("s"),
                paths.map { Route("api.example", "GET", it, true, Resource("order"), Action("read"), TargetId("t")) },
            ),
        ),
    )

    private fun port(scopes: ProtectionScopes = scopes(listOf("orders"))): AccessPort = AccessService(
        scopes,
        { credential, _ -> authenticate(credential) },
        object : DecisionPort {
            override fun decide(request: DecisionRequest) = this@AccessTest.decide(request)
        },
        object : TargetPort {
            override fun forward(release: Release, exchange: ReleasedExchange): RunningAccess {
                releases += release
                return target(exchange)
            }
        },
        object : EvidencePort {
            override fun record(evidence: Evidence) {
                this@AccessTest.record(evidence)
                this@AccessTest.evidence += evidence
            }
        },
        object : TimePort {
            override fun now() = this@AccessTest.now()
            override fun elapsed() = this@AccessTest.elapsed
        },
        tick = Duration.ofMillis(1),
        startThread = {
            if (threads-- <= 0) throw OutOfMemoryError("unable to create native thread")
            onThread(Thread.ofPlatform().daemon().start(it))
        },
    )

    private fun running(onTerminate: () -> Unit = {}, await: () -> Unit) = object : RunningAccess {
        override fun awaitEnd() = await()
        override fun terminate() {
            terminated += Unit
            onTerminate()
        }
    }

    /** Ein Ziel, das erst mit der Beendigung zurückkehrt. */
    private fun stream(begin: () -> Unit): RunningAccess {
        val ended = CountDownLatch(1)
        return running(onTerminate = ended::countDown) {
            begin()
            ended.await()
        }
    }

    private fun answer(exchange: ReleasedExchange) = running {
        while (true) caller.seenByTarget += exchange.receive() ?: break
        exchange.respond("200", emptyList())
        exchange.send(byteArrayOf(7))
        exchange.complete(emptyList())
    }

    private fun access(port: AccessPort = port()) = port.access(AccessRequest(call, Credential("token")), caller)

    private fun assertDenied(reason: DenialReason, result: AccessResult = access()) {
        assertEquals(reason, (result as AccessResult.Denied).reason)
        assertEquals(emptyList<Release>(), releases)
        assertEquals(emptyList<String>(), caller.events)
    }

    private fun assertEnd(
        end: AccessEnd,
        result: AccessResult = access(),
        terminations: Int = if (end == AccessEnd.COMPLETED) 0 else 1,
    ) {
        assertEquals(end, (result as AccessResult.Forwarded).end)
        assertEquals(1, releases.size)
        assertEquals(1, caller.events.count { it == "close" })
        assertEquals(terminations, terminated.size)
        if (result.evidenceRecorded) {
            assertEquals(listOf(end), evidence.filterIsInstance<Evidence.Ended>().map { it.end })
        }
    }

    private fun assertClosed(use: () -> Any?) {
        assertThrows(ExchangeClosedException::class.java) { use() }
    }

    private fun reset() {
        now = { start }
        elapsed = Duration.ZERO
        listOf(releases, evidence, terminated, caller.events).forEach { it.clear() }
    }

    @Test
    fun `gueltige Entscheidung erreicht das Ziel mit genau diesem Aufruf`() {
        val result = access()
        assertEnd(AccessEnd.COMPLETED, result)
        assertTrue(result.evidenceRecorded)
        assertSame(call, releases.single().call)
        assertEquals(TargetId("t"), releases.single().target)
        assertEquals(result.accessId, releases.single().accessId)
        assertEquals(listOf("respond 200", "send", "complete", "close"), caller.events)
        assertEquals(2, caller.seenByTarget.size)
        assertEquals(listOf(Evidence.Started::class, Evidence.Ended::class), evidence.map { it::class })
        assertEquals(setOf(result.accessId), evidence.map { it.accessId }.toSet())
    }

    @Test
    fun `der Beginn liegt vor der Weiterleitung fest`() {
        var before = -1
        target = {
            before = evidence.size
            answer(it)
        }
        assertEnd(AccessEnd.COMPLETED)
        assertEquals(1, before)
    }

    @Test
    fun `jede Anfrage braucht ihre eigene Entscheidung`() {
        var first: DecisionRequest? = null
        decide = { request -> Decision.Permit(first ?: request.also { first = it }, Validity(end)) }
        val port = port()
        val one = access(port)
        assertEnd(AccessEnd.COMPLETED, one)
        val two = access(port) as AccessResult.Denied
        assertEquals(DenialReason.DECISION_MISMATCH, two.reason)
        assertNotEquals(one.accessId, two.accessId)
        assertEquals(1, releases.size)
    }

    @Test
    fun `ohne eindeutige Zuordnung wird verweigert`() {
        assertDenied(DenialReason.SCOPE_UNASSIGNED, access(port(scopes(listOf("users")))))
        assertDenied(DenialReason.SCOPE_UNASSIGNED, access(port(scopes(listOf("orders"), listOf("orders", "1")))))
        assertNull((evidence.first() as Evidence.Denied).facts)
    }

    @Test
    fun `ohne gueltigen Zugangsnachweis wird verweigert`() {
        var asked = false
        decide = {
            asked = true
            Decision.Permit(it, Validity(end))
        }
        assertDenied(DenialReason.UNAUTHENTICATED, port().access(AccessRequest(call, null), caller))
        authenticate = { null }
        assertDenied(DenialReason.UNAUTHENTICATED)
        authenticate = { context(start) }
        assertDenied(DenialReason.UNAUTHENTICATED)
        authenticate = { error("keine Schluessel") }
        assertDenied(DenialReason.TRUST_ANCHOR_UNAVAILABLE)
        assertFalse(asked)
        assertTrue(evidence.all { (it as Evidence.Denied).facts!!.principal == null })
    }

    @Test
    fun `fehlende abgelaufene und fremde Entscheidung verweigern`() {
        decide = { Decision.Deny }
        assertDenied(DenialReason.FORBIDDEN)
        decide = { Decision.Permit(it, Validity(start)) }
        assertDenied(DenialReason.EXPIRED)
        decide = { Decision.Permit(it.copy(resource = Resource("other")), Validity(end)) }
        assertDenied(DenialReason.DECISION_MISMATCH)
        assertEquals(3, evidence.size)
        evidence.forEach {
            val facts = (it as Evidence.Denied).facts!!
            assertEquals(Resource("order"), facts.resource)
            assertEquals(Principal(Issuer("i"), "p"), facts.principal)
        }
    }

    @Test
    fun `jeder Fehler des Entscheidungsports verweigert`() {
        listOf(IllegalStateException(), NoClassDefFoundError(), ExchangeClosedException()).forEach { failure ->
            decide = { throw failure }
            assertDenied(DenialReason.DECISION_UNAVAILABLE)
        }
    }

    @Test
    fun `null aus einem Java-Adapter verweigert`() {
        decide = { fromJava() }
        assertDenied(DenialReason.DECISION_UNAVAILABLE)
        now = { fromJava() }
        assertDenied(DenialReason.TIME_UNAVAILABLE)
        now = { start }
        decide = {
            now = { fromJava() }
            Decision.Permit(it, Validity(end))
        }
        assertDenied(DenialReason.TIME_UNAVAILABLE)
    }

    @Test
    fun `null statt eines laufenden Zugriffs ist ein unklarer Ausgang`() {
        target = { fromJava() }
        val result = access() as AccessResult.Forwarded
        assertEquals(AccessEnd.UNKNOWN, result.end)
        assertEquals(listOf("close"), caller.events)
    }

    @Test
    fun `Unterbrechung verweigert und bleibt am Thread sichtbar`() {
        decide = { throw InterruptedException() }
        val result = access()
        assertTrue(Thread.interrupted())
        assertDenied(DenialReason.DECISION_UNAVAILABLE, result)
    }

    @Test
    fun `Unterbrechung waehrend der Weiterleitung beendet den Zugriff und bleibt sichtbar`() {
        listOf<() -> Unit>({ throw InterruptedException() }, { Thread.currentThread().interrupt() }).forEach {
            reset()
            target = { _ -> running(await = it) }
            val result = access()
            assertTrue(Thread.interrupted())
            assertEnd(AccessEnd.UNKNOWN, result)
            assertTrue(result.evidenceRecorded)
        }
    }

    @Test
    fun `ohne festgehaltenen Beginn wird verweigert`() {
        record = { error("Ablage fehlt") }
        val result = access()
        assertDenied(DenialReason.EVIDENCE_UNAVAILABLE, result)
        assertFalse(result.evidenceRecorded)
    }

    @Test
    fun `ohne Zeitquelle wird verweigert`() {
        now = { error("keine Uhr") }
        assertDenied(DenialReason.TIME_UNAVAILABLE)
    }

    @Test
    fun `Ablauf waehrend des Festhaltens verweigert`() {
        record = { now = { end } }
        assertDenied(DenialReason.EXPIRED)
        assertEquals(listOf(Evidence.Started::class, Evidence.Denied::class), evidence.map { it::class })
    }

    @Test
    fun `eine waehrend der Entscheidung zurueckgestellte Uhr verlaengert nichts`() {
        decide = {
            now = { start.minusSeconds(3600) }
            elapsed = Duration.ofSeconds(60)
            Decision.Permit(it, Validity(end))
        }
        assertDenied(DenialReason.EXPIRED)
    }

    @Test
    fun `mit der Freigabe endet der Strom und nichts passiert mehr`() {
        lateinit var exchange: ReleasedExchange
        target = {
            exchange = it
            stream {
                it.respond("200", emptyList())
                it.send(byteArrayOf(1))
                now = { end }
            }
        }
        assertEnd(AccessEnd.TERMINATION_REQUESTED)
        now = { start }
        assertClosed { exchange.receive() }
        assertClosed { exchange.respond("200", emptyList()) }
        assertClosed { exchange.send(byteArrayOf(1)) }
        assertClosed { exchange.complete(emptyList()) }
        assertEquals(listOf("respond 200", "send", "close"), caller.events)
    }

    @Test
    fun `eine zurueckgestellte Uhr verlaengert den Strom nicht`() {
        target = {
            stream {
                now = { start.minusSeconds(3600) }
                elapsed = Duration.ofSeconds(60)
            }
        }
        assertEnd(AccessEnd.TERMINATION_REQUESTED)
    }

    @Test
    fun `ein blockierter Zieladapter haelt das Ende nicht auf`() {
        val release = CountDownLatch(1)
        target = {
            running(onTerminate = { release.await() }) {
                now = { end }
                release.await()
            }
        }
        val access = Thread.startVirtualThread { access() }
        while (evidence.none { it is Evidence.Ended }) Thread.sleep(1)
        assertTrue(access.isAlive)
        assertEquals(listOf("close"), caller.events)
        assertEquals(AccessEnd.UNKNOWN, (evidence.last() as Evidence.Ended).end)
        release.countDown()
        access.join()
        assertEquals(2, evidence.size)
    }

    @Test
    fun `endet die Freigabe waehrend forward wird der spaete Zugriff beendet`() {
        target = {
            now = { end }
            while (evidence.none { it is Evidence.Ended }) Thread.sleep(1)
            running { error("nicht mehr warten") }
        }
        assertEnd(AccessEnd.UNKNOWN)
    }

    @Test
    @Timeout(60, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    fun `die Beendigung wird hoechstens einmal angefordert`() {
        val ended = { evidence.any { it is Evidence.Ended } }
        repeat(200) { round ->
            reset()
            target = {
                now = { end }
                repeat(round * 100) { Thread.onSpinWait() }
                running { while (!ended()) Thread.onSpinWait() }
            }
            access()
            assertTrue(terminated.size <= 1, "Runde $round: ${terminated.size}")
        }
    }

    @Test
    fun `laeuft die Freigabe beim Lesen ab erhaelt das Ziel den Abschnitt nicht`() {
        caller.onReceive = { now = { end } }
        var refused: Throwable? = null
        target = {
            stream { refused = runCatching { it.receive() }.exceptionOrNull() }
        }
        assertEnd(AccessEnd.TERMINATION_REQUESTED)
        assertTrue(refused is ExchangeClosedException)
    }

    @Test
    fun `beide Richtungen laufen in eigenen Threads und das Ende loest wartende Leser`() {
        val blocked = CountDownLatch(1)
        val ended = CountDownLatch(1)
        caller.onReceive = {
            blocked.countDown()
            caller.closed.await()
            error("geschlossen")
        }
        target = {
            Thread.startVirtualThread {
                runCatching { it.receive() }
                ended.countDown()
            }
            running {
                Thread.startVirtualThread {
                    blocked.await()
                    it.respond("200", emptyList())
                    it.send(byteArrayOf(1))
                    it.complete(emptyList())
                }.join()
            }
        }
        assertEnd(AccessEnd.COMPLETED)
        ended.await()
    }

    @Test
    fun `nach vollstaendiger Antwort aendert der Ablauf das Ergebnis nicht`() {
        target = {
            running {
                it.respond("200", emptyList())
                it.complete(emptyList())
                now = { end }
                while (evidence.none { entry -> entry is Evidence.Ended }) Thread.sleep(1)
            }
        }
        assertEnd(AccessEnd.COMPLETED, terminations = 1)
    }

    @Test
    fun `nach vollstaendiger Antwort beendet der Ablauf ein wartendes Ziel`() {
        target = {
            stream {
                it.respond("200", emptyList())
                it.complete(emptyList())
                now = { end }
            }
        }
        assertEnd(AccessEnd.COMPLETED, terminations = 1)
    }

    @Test
    fun `eine Ausnahme nach vollstaendiger Antwort aendert das Ergebnis nicht`() {
        target = {
            running {
                it.respond("200", emptyList())
                it.complete(emptyList())
                error("zu spaet")
            }
        }
        assertEnd(AccessEnd.COMPLETED)
    }

    @Test
    fun `eine Unterbrechung beim Trennen laesst Ergebnis und Nachweis bestehen`() {
        val closing = CountDownLatch(1)
        caller.onClose = {
            closing.countDown()
            Thread.sleep(200)
        }
        var result: AccessResult? = null
        var flag = false
        val access = Thread.ofPlatform().start {
            result = access()
            flag = Thread.interrupted()
        }
        closing.await()
        access.interrupt()
        access.join()
        assertEnd(AccessEnd.COMPLETED, result!!)
        assertTrue(flag)
    }

    @Test
    fun `eine Unterbrechung im Helfer ist keine des Aufrufers`() {
        caller.onClose = { throw InterruptedException() }
        assertEnd(AccessEnd.COMPLETED)
        assertFalse(Thread.interrupted())
    }

    @Test
    fun `Ablauf waehrend der Waechter startet verweigert`() {
        listOf<(Thread) -> Unit>({ }, { it.join() }).forEach { wait ->
            reset()
            onThread = {
                now = { end }
                wait(it)
                it
            }
            assertDenied(DenialReason.EXPIRED)
            assertEquals(listOf(Evidence.Started::class, Evidence.Denied::class), evidence.map { it::class })
        }
    }

    @Test
    fun `ein vom Waechter festgestellter Ablauf gilt auch nach einem Ruecksprung der Uhr`() {
        onThread = {
            now = { end }
            it.join()
            now = { start }
            it
        }
        assertDenied(DenialReason.EXPIRED)
    }

    @Test
    fun `Ausfall der Uhr waehrend der Waechter startet nennt die Uhr als Grund`() {
        onThread = {
            now = { error("keine Uhr") }
            it
        }
        assertDenied(DenialReason.TIME_UNAVAILABLE)
    }

    @Test
    fun `ohne Thread fuer den Waechter wird verweigert`() {
        threads = 0
        assertDenied(DenialReason.RESOURCES_EXHAUSTED)
        assertEquals(listOf(Evidence.Started::class, Evidence.Denied::class), evidence.map { it::class })
    }

    @Test
    fun `ohne Threads fuer die Helfer bleiben Ende und Nachweis vollstaendig`() {
        listOf<Pair<AccessEnd, (ReleasedExchange) -> RunningAccess>>(
            AccessEnd.COMPLETED to { answer(it) },
            AccessEnd.TERMINATION_REQUESTED to { stream { now = { end } } },
        ).forEach { (expected, behaviour) ->
            reset()
            threads = 1
            target = behaviour
            val result = access()
            assertEnd(expected, result)
            assertTrue(result.evidenceRecorded)
        }
    }

    @Test
    fun `ein haengendes Trennen haelt das Ergebnis nicht auf`() {
        val hold = CountDownLatch(1)
        caller.onClose = { hold.await() }
        assertEnd(AccessEnd.COMPLETED)
        hold.countDown()
    }

    @Test
    fun `die Uhr des Zugriffs laeuft schon waehrend der Authentisierung`() {
        authenticate = {
            now = { start.minusSeconds(3600) }
            elapsed = Duration.ofSeconds(60)
            context(end.plusSeconds(60))
        }
        assertDenied(DenialReason.EXPIRED)
    }

    @Test
    fun `blockierte virtuelle Threads halten das Ende nicht auf`() {
        val hold = CountDownLatch(1)
        val blocked = List(2 * Runtime.getRuntime().availableProcessors()) {
            Thread.startVirtualThread { synchronized(Any()) { hold.await() } }
        }
        try {
            target = { stream { now = { end } } }
            assertEnd(AccessEnd.TERMINATION_REQUESTED)
        } finally {
            hold.countDown()
            blocked.forEach { it.join() }
        }
    }

    @Test
    fun `unklarer Ausgang wird weder wiederholt noch als Erfolg gewertet`() {
        val outcomes = listOf<(ReleasedExchange) -> RunningAccess>(
            { running { error("Verbindung verloren") } },
            { running { } },
            { running { it.respond("200", emptyList()) } },
            { running { it.complete(emptyList()) } },
            { running { it.send(byteArrayOf(1)) } },
            { running(onTerminate = { error("nicht beendbar") }) { now = { end } } },
        )
        outcomes.forEach {
            reset()
            target = it
            assertEnd(AccessEnd.UNKNOWN)
        }
        reset()
        target = { error("Verbindung verloren") }
        assertEquals(AccessEnd.UNKNOWN, (access() as AccessResult.Forwarded).end)
        assertEquals(1, releases.size)
    }

    @Test
    fun `ohne begonnene Antwort erreicht nichts den Aufrufer und sie beginnt nur einmal`() {
        target = {
            running {
                assertThrows(IllegalStateException::class.java) { it.send(byteArrayOf(1)) }
                assertThrows(IllegalStateException::class.java) { it.complete(emptyList()) }
                it.respond("200", emptyList())
                assertThrows(IllegalStateException::class.java) { it.respond("500", emptyList()) }
                it.complete(emptyList())
                assertThrows(IllegalStateException::class.java) { it.complete(emptyList()) }
            }
        }
        assertEnd(AccessEnd.COMPLETED)
        assertEquals(listOf("respond 200", "complete", "close"), caller.events)
    }

    @Test
    fun `nach einer gescheiterten Uebergabe gilt keine Antwort als vollstaendig`() {
        caller.onSend = { error("Aufrufer getrennt") }
        target = {
            running {
                it.respond("200", emptyList())
                runCatching { it.send(byteArrayOf(1)) }
                it.complete(emptyList())
            }
        }
        assertEnd(AccessEnd.UNKNOWN)
        reset()
        caller.onReceive = { error("Aufrufer getrennt") }
        target = {
            running {
                runCatching { it.receive() }
                it.respond("200", emptyList())
            }
        }
        assertEnd(AccessEnd.UNKNOWN)
        assertEquals(listOf("close"), caller.events)
    }

    @Test
    fun `faellt die Uhr aus endet der Zugriff`() {
        var refused: Throwable? = null
        target = {
            stream {
                it.respond("200", emptyList())
                now = { error("keine Uhr") }
                refused = runCatching { it.send(byteArrayOf(1)) }.exceptionOrNull()
            }
        }
        val result = access()
        assertEnd(AccessEnd.TERMINATION_REQUESTED, result)
        assertTrue(refused is ExchangeClosedException)
        assertFalse(result.evidenceRecorded)
        assertEquals(listOf("respond 200", "close"), caller.events)
    }

    @Test
    fun `fehlt der Nachweis des Endes wird die Luecke ausgewiesen`() {
        record = { if (it is Evidence.Ended) error("Ablage fehlt") }
        val result = access()
        assertEnd(AccessEnd.COMPLETED, result)
        assertFalse(result.evidenceRecorded)
    }

    @Test
    fun `der gelieferte Zusammenbau erreicht das Ziel nur mit gueltigem Token`() {
        val service = port() as AccessService
        val issuer = Issuer("https://idp.example")
        var anchor: () -> TrustedKeys = { TrustedKeys(issuer, listOf(TestTokens.key(ES256)), start) }
        val anchors = object : TrustAnchorPort {
            override fun keys(issuer: Issuer) = anchor()
        }
        val trusted = TrustedIssuers(listOf(TrustedIssuer(issuer, "orders", TokenType.Header("at+jwt"))))
        val shipped = OpenPep.accessPort(
            service.scopes, trusted, anchors, service.decisions, service.targets, service.evidence, service.time,
        )
        fun token(seconds: Long) = TestTokens.sign(
            """{"alg":"ES256","typ":"at+jwt","kid":"ES256"}""",
            """{"iss":"https://idp.example","sub":"p","aud":"orders","iat":${start.epochSecond},""" +
                """"exp":${start.epochSecond + seconds}}""",
            ES256,
        )
        fun access(token: String) = shipped.access(AccessRequest(call, Credential(token)), caller)

        assertDenied(DenialReason.UNAUTHENTICATED, access("token"))
        assertDenied(DenialReason.UNAUTHENTICATED, access(token(901)))
        anchor = { error("nicht erreichbar") }
        assertDenied(DenialReason.TRUST_ANCHOR_UNAVAILABLE, access(token(30)))
        anchor = { TrustedKeys(issuer, listOf(TestTokens.key(ES256)), start) }
        decide = { Decision.Deny }
        assertDenied(DenialReason.FORBIDDEN, access(token(30)))
        decide = { Decision.Permit(it, Validity(end)) }
        evidence.clear()
        assertEnd(AccessEnd.COMPLETED, access(token(30)))
        assertEquals(Principal(issuer, "p"), releases.single().context.principal)
        assertEquals(start.plusSeconds(35), releases.single().validity.until)
    }

    /** Liefert null, wo Kotlin keines erwartet, wie es ein Java-Adapter kann. */
    private fun <T> fromJava(): T = ThreadLocal<T>().get()

    private class Caller : Exchange {
        val events = CopyOnWriteArrayList<String>()
        val seenByTarget = mutableListOf<ByteArray>()
        val closed = CountDownLatch(1)
        var onReceive: () -> Unit = {}
        var onSend: () -> Unit = {}
        var onClose: () -> Unit = {}
        private val chunks = ArrayDeque(listOf(byteArrayOf(1), byteArrayOf(2)))

        override fun receive(): ByteArray? = chunks.removeFirstOrNull().also { onReceive() }
        override fun respond(status: String, metadata: List<Attribute>) {
            events += "respond $status"
        }
        override fun send(chunk: ByteArray) {
            onSend()
            events += "send"
        }
        override fun complete(trailers: List<Attribute>) {
            events += "complete"
        }
        override fun close() {
            events += "close"
            closed.countDown()
            onClose()
        }
    }
}
