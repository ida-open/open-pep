package io.github.pt9912.openpep.domain

import java.time.Instant

/** Gültigkeit bis ausschließlich [until]: Mit Erreichen von [until] ist sie beendet (LH-FA-12). */
public data class Validity(public val until: Instant) {
    public fun covers(now: Instant): Boolean = now < until

    public fun shorterOf(other: Validity): Validity = if (until <= other.until) this else other
}
