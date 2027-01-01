package io.github.pt9912.openpep.domain

/** Ende eines weitergeleiteten Zugriffs. */
public enum class AccessEnd {
    /** Das Ziel hat geantwortet, und die Antwort ist vollständig übergeben. */
    COMPLETED,

    /**
     * Die Freigabe endete, und die Beendigung ist angefordert. Grenze: Das belegt nicht, dass ein im Ziel ausgelöster
     * Vorgang beendet ist (LH-FA-12).
     */
    TERMINATION_REQUESTED,

    /** Unklarer Ausgang: Der Aufruf kann im Ziel gewirkt haben. */
    UNKNOWN,
}
