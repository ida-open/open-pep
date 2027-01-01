package io.github.pt9912.openpep.domain

/**
 * Codepunkte, deren Unicode-Normalisierung `.`, `/`, `\`, `%` oder `;` enthält; ein Test vergleicht sie mit dem JDK.
 * Dazu die Schrägstriche U+2044, U+2215 und U+29F8, die keine Normalisierung abbildet.
 */
private val LOOKALIKES: List<IntRange> = listOf(
    0x2044..0x2044, 0x2215..0x2215, 0x29F8..0x29F8,
    0x37E..0x37E, 0x2024..0x2026, 0x2100..0x2101, 0x2105..0x2106, 0x2488..0x249B, 0x33C2..0x33C2,
    0x33C7..0x33C7, 0x33D8..0x33D8, 0xFE14..0xFE14, 0xFE19..0xFE19, 0xFE30..0xFE30, 0xFE52..0xFE52,
    0xFE54..0xFE54, 0xFE68..0xFE68, 0xFE6A..0xFE6A, 0xFF05..0xFF05, 0xFF0E..0xFF0F, 0xFF1B..0xFF1B,
    0xFF3C..0xFF3C, 0x1F100..0x1F100,
)

internal fun isPlainName(name: String): Boolean = name.isNotBlank() && name.none { it.isISOControl() }

private fun isUnambiguous(segment: String): Boolean =
    segment.isNotEmpty() && segment.any { it != '.' } && segment == segment.trim() &&
        segment.none { it in "/\\%;" || it.isISOControl() } &&
        segment.codePoints().noneMatch { point -> isFormat(point) || LOOKALIKES.any { point in it } } &&
        runCatching { segment.encodeToByteArray(throwOnInvalidSequence = true) }.isSuccess

private fun isFormat(point: Int): Boolean = Character.getType(point) == Character.FORMAT.toInt()

/** Ein leeres letztes Segment steht für ein abschließendes Trennzeichen; allein ist es mehrdeutig. */
internal fun isUnambiguous(path: List<String>): Boolean {
    val segments = if (path.size > 1 && path.last().isEmpty()) path.dropLast(1) else path
    return segments.all { isUnambiguous(it) }
}
