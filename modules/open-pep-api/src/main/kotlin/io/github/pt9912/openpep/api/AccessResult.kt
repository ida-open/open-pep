package io.github.pt9912.openpep.api

import io.github.pt9912.openpep.domain.AccessEnd
import io.github.pt9912.openpep.domain.AccessId
import io.github.pt9912.openpep.domain.DenialReason

/** Ausgang eines Zugriffs. [evidenceRecorded] ist falsch, wenn sein letzter Nachweis fehlt (Nachweislücke). */
public sealed interface AccessResult {
    public val accessId: AccessId
    public val evidenceRecorded: Boolean

    /** Nichts wurde weitergeleitet, und der [Exchange] ist unberührt; der Driving Adapter antwortet selbst. */
    public data class Denied(
        override val accessId: AccessId,
        public val reason: DenialReason,
        override val evidenceRecorded: Boolean,
    ) : AccessResult

    /**
     * Weitergeleitet, und [Exchange.close] ist aufgerufen. Außer bei [AccessEnd.COMPLETED] ist die Antwort
     * unvollständig; der Driving Adapter wiederholt den Aufruf nicht.
     */
    public data class Forwarded(
        override val accessId: AccessId,
        public val end: AccessEnd,
        override val evidenceRecorded: Boolean,
    ) : AccessResult
}
