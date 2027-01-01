package io.github.pt9912.openpep.domain

import java.time.Instant

/**
 * Nachweis zu einem Zugriff, über [accessId] korrelierbar. Zusage: Er enthält weder Zugangsnachweis noch Pfad,
 * Parameter oder Metadaten des Aufrufs (LH-FA-15, LH-QA-04).
 */
public sealed interface Evidence {
    public val accessId: AccessId
    public val at: Instant

    /** Worum es ging; [principal] und [tenant] fehlen, solange der Aufrufer nicht authentisiert ist. */
    public data class Facts(
        public val scope: ScopeId,
        public val resource: Resource,
        public val action: Action,
        public val target: TargetId,
        public val principal: Principal?,
        public val tenant: TenantId?,
    )

    /** Erlaubt und unmittelbar vor der Weiterleitung. Abgrenzung: Er belegt nicht, dass weitergeleitet wurde. */
    public data class Started(
        override val accessId: AccessId,
        override val at: Instant,
        public val facts: Facts,
        public val validity: Validity,
    ) : Evidence

    /**
     * Verweigert; folgt er auf [Started], wurde trotz Erlaubnis nicht weitergeleitet. [facts] fehlt, wenn der Aufruf
     * keinem Schutzbereich zugeordnet ist.
     */
    public data class Denied(
        override val accessId: AccessId,
        override val at: Instant,
        public val reason: DenialReason,
        public val facts: Facts?,
    ) : Evidence

    /** Weitergeleitet und beendet. */
    public data class Ended(
        override val accessId: AccessId,
        override val at: Instant,
        public val end: AccessEnd,
    ) : Evidence
}
