package io.github.pt9912.openpep.domain

import java.time.Instant

/** Alles, woran eine Entscheidung gebunden ist: Zugriff, Kontext, Zuordnung und der vollständige Aufruf (LH-FA-05). */
public data class DecisionRequest(
    public val accessId: AccessId,
    public val context: SecurityContext,
    public val scope: ScopeId,
    public val resource: Resource,
    public val action: Action,
    public val target: TargetId,
    public val call: Call,
) {
    /**
     * Prüft [decision] gegen diese Anfrage. Zusage: Eine Freigabe entsteht nur aus einer Erlaubnis für genau diese
     * Anfrage, solange Erlaubnis und Sicherheitskontext bei [now] gelten; sie endet mit dem früheren der beiden Enden.
     */
    public fun authorize(decision: Decision, now: Instant): Authorization = when (decision) {
        Decision.Deny -> Authorization.Refused(DenialReason.FORBIDDEN)
        is Decision.Permit -> {
            val validity = decision.validity.shorterOf(context.validity)
            when {
                decision.request != this -> Authorization.Refused(DenialReason.DECISION_MISMATCH)
                !validity.covers(now) -> Authorization.Refused(DenialReason.EXPIRED)
                else -> Authorization.Granted(Release(this, validity))
            }
        }
    }
}
