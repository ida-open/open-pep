package io.github.pt9912.openpep.domain

/** Antwort einer Entscheidungsinstanz. Allein [Permit] kann zu einer Freigabe führen (LH-FA-05). */
public sealed interface Decision {
    /**
     * Erlaubnis für genau [request] bis [validity]. [request] ist die Anfrage, zu der die Instanz geantwortet hat; ein
     * Adapter bestimmt sie aus der Antwort und übernimmt nicht ungeprüft die zuletzt gestellte.
     */
    public data class Permit(public val request: DecisionRequest, public val validity: Validity) : Decision

    /** Verbot; auch jede Antwort, die ein Adapter nicht als Erlaubnis erkennt. */
    public data object Deny : Decision
}
