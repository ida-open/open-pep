package io.github.pt9912.openpep.adapterapi

import java.time.Duration
import java.time.Instant

/**
 * Zeitquelle (ARC-020); die einzige, nach der das Hexagon Gültigkeit bestimmt.
 * Grenze: Bis zum ersten Release ist der Port nicht stabil.
 */
public interface TimePort {
    /** Aktuelle Zeit; sie darf springen, wenn die Uhr des Hosts verstellt wird. */
    public fun now(): Instant

    /** Zeit seit einem beliebigen, festen Nullpunkt; sie läuft nie rückwärts und folgt keiner Verstellung der Uhr. */
    public fun elapsed(): Duration
}
