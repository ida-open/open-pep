package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.api.AccessRequest
import io.github.pt9912.openpep.api.AccessResult
import io.github.pt9912.openpep.api.Exchange
import io.github.pt9912.openpep.domain.AccessId
import io.github.pt9912.openpep.domain.Authorization
import io.github.pt9912.openpep.domain.DecisionRequest
import io.github.pt9912.openpep.domain.DenialReason
import io.github.pt9912.openpep.domain.Evidence
import io.github.pt9912.openpep.domain.Release
import java.time.Instant
import java.util.UUID

/**
 * Ein Zugriff: zuordnen, authentisieren, entscheiden, Beginn festhalten, Gültigkeit prüfen, weiterleiten, Ergebnis
 * festhalten (LH-FA-07). Zusage: Vor der Weiterleitung verweigert jeder Fehler; was danach geschieht, regelt
 * [ForwardedAccess].
 */
internal class AccessRun(
    private val service: AccessService,
    private val request: AccessRequest,
    private val exchange: Exchange,
) {
    private val accessId = AccessId(UUID.randomUUID().toString())
    private var clock: AccessClock? = null
    private var facts: Evidence.Facts? = null

    @Volatile
    private var interrupted = false

    fun run(): AccessResult =
        try {
            forward(release())
        } catch (denial: Denial) {
            val recorded = record { Evidence.Denied(accessId, it, denial.reason, facts) }
            AccessResult.Denied(accessId, denial.reason, recorded)
        } finally {
            if (interrupted) Thread.currentThread().interrupt()
        }

    private fun release(): Release {
        clock = orDeny(DenialReason.TIME_UNAVAILABLE) { AccessClock(service.time) }
        val assignment = service.scopes.assign(request.call) ?: throw Denial(DenialReason.SCOPE_UNASSIGNED)
        val route = assignment.route
        val unauthenticated = Evidence.Facts(
            assignment.scope, route.resource, route.action, route.target, principal = null, tenant = null,
        )
        facts = unauthenticated

        val credential = request.credential ?: throw Denial(DenialReason.UNAUTHENTICATED)
        val context = orDeny(DenialReason.TRUST_ANCHOR_UNAVAILABLE) {
            service.authentication.authenticate(credential, ::now)
        } ?: throw Denial(DenialReason.UNAUTHENTICATED)
        if (!context.validity.covers(now())) throw Denial(DenialReason.UNAUTHENTICATED)
        val known = unauthenticated.copy(principal = context.principal, tenant = context.tenant)
        facts = known

        val question = DecisionRequest(
            accessId, context, assignment.scope, route.resource, route.action, route.target, request.call,
        )
        // Auch die Prüfung der Antwort liegt im Block: Ein Java-Adapter kann null liefern.
        val authorization = orDeny(DenialReason.DECISION_UNAVAILABLE) {
            question.authorize(service.decisions.decide(question), now())
        }
        val release = when (authorization) {
            is Authorization.Granted -> authorization.release
            is Authorization.Refused -> throw Denial(authorization.reason)
        }

        orDeny(DenialReason.EVIDENCE_UNAVAILABLE) {
            service.evidence.record(Evidence.Started(accessId, now(), known, release.validity))
        }
        return release
    }

    private fun forward(release: Release): AccessResult {
        val access = ForwardedAccess(service, exchange, release, checkNotNull(clock), { interrupted = true }) { end ->
            AccessResult.Forwarded(accessId, end, record { Evidence.Ended(accessId, it, end) })
        }
        val guard = orDeny(DenialReason.RESOURCES_EXHAUSTED) { access.startGuard() }
        // Zwischen dieser Prüfung und dem Ziel in run steht nichts mehr.
        val begun = orDeny(DenialReason.TIME_UNAVAILABLE) { access.begin(guard) }
        if (!begun) throw Denial(DenialReason.EXPIRED)
        return access.run(guard)
    }

    private fun now(): Instant = orDeny(DenialReason.TIME_UNAVAILABLE) { checkNotNull(clock).now() }

    private fun record(evidence: (Instant) -> Evidence): Boolean =
        attempt { service.evidence.record(evidence((clock ?: AccessClock(service.time)).now())) }.isSuccess

    private fun <T> orDeny(reason: DenialReason, block: () -> T): T =
        attempt(block).getOrElse { throw it as? Denial ?: Denial(reason) }

    /** Fängt jeden Fehler eines Adapters, auch [Error]; eine Unterbrechung gibt [run] am Ende an den Thread zurück. */
    private fun <T> attempt(block: () -> T): Result<T> =
        runCatching(block).onFailure { if (it is InterruptedException) interrupted = true }

    private class Denial(val reason: DenialReason) : RuntimeException(null, null, false, false)
}
