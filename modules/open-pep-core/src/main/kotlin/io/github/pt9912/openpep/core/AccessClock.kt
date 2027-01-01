package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.adapterapi.TimePort
import java.time.Instant

/**
 * Uhr eines Zugriffs. Zusage: Sie geht seit ihrem Beginn nie langsamer, als Zeit vergeht; eine zurückgestellte Uhr des
 * Hosts verlängert keine Freigabe, eine vorgestellte verkürzt sie.
 */
internal class AccessClock(private val time: TimePort) {
    private val start = time.now()
    private val origin = time.elapsed()

    fun now(): Instant = maxOf(time.now(), start.plus(time.elapsed().minus(origin)))
}
