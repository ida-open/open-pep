package io.github.pt9912.openpep.domain

/** Grund einer Verweigerung. In jedem Fall wurde nichts an das Ziel weitergeleitet. */
public enum class DenialReason {
    /** Keine oder mehr als eine Route erfasst den Aufruf. */
    SCOPE_UNASSIGNED,

    /** Der Zugangsnachweis fehlt, ist ungültig oder abgelaufen. */
    UNAUTHENTICATED,

    /** Der Vertrauensanker ist nicht nutzbar. */
    TRUST_ANCHOR_UNAVAILABLE,

    /** Die Entscheidungsinstanz hat nicht erlaubt. */
    FORBIDDEN,

    /** Die Entscheidung gilt für eine andere Anfrage. */
    DECISION_MISMATCH,

    /** Die Entscheidungsinstanz ist nicht nutzbar. */
    DECISION_UNAVAILABLE,

    /** Erlaubnis oder Sicherheitskontext endete vor der Weiterleitung. */
    EXPIRED,

    /** Der Beginn ließ sich nicht dauerhaft festhalten. */
    EVIDENCE_UNAVAILABLE,

    /** Für die Überwachung des Zugriffs fehlen Ressourcen. */
    RESOURCES_EXHAUSTED,

    /** Die Zeitquelle ist nicht nutzbar. */
    TIME_UNAVAILABLE,
}
