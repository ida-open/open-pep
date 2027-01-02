package io.github.pt9912.openpep.core

/** Zahl in der Schreibweise des Dokuments; erst der Nutzer wandelt sie um. */
internal data class JsonNumber(val text: String)

/** Das Dokument ist kein eindeutiges JSON-Objekt. */
internal class JsonException : RuntimeException(null, null, false, false)

/**
 * Liest ein JSON-Objekt nach RFC 8259. Zusage: Doppelte Namen, ungültiges UTF-8, einzelne Surrogate, Text nach dem
 * Objekt und eine Schachtelung über [MAX_DEPTH] sind ein Fehler, damit zwei Leser dasselbe Token nicht verschieden
 * verstehen. Werte sind [Map], [List], [String], [Boolean], [JsonNumber] oder null.
 */
internal class Json private constructor(private val text: String) {
    private var at = 0

    private fun document(): Map<String, Any?> {
        space()
        if (peek() != '{') fail()
        val value = members(1)
        space()
        if (at != text.length) fail()
        return value
    }

    private fun value(depth: Int): Any? {
        if (depth > MAX_DEPTH) fail()
        return when (peek()) {
            '{' -> members(depth)
            '[' -> elements(depth)
            '"' -> string()
            't' -> word("true", true)
            'f' -> word("false", false)
            'n' -> word("null", null)
            else -> number()
        }
    }

    private fun members(depth: Int): Map<String, Any?> {
        val members = LinkedHashMap<String, Any?>()
        sequence('}') {
            val name = string()
            space()
            expect(':')
            space()
            if (name in members) fail()
            members[name] = value(depth + 1)
        }
        return members
    }

    private fun elements(depth: Int): List<Any?> = buildList { sequence(']') { add(value(depth + 1)) } }

    private fun sequence(end: Char, item: () -> Unit) {
        at++
        space()
        if (peek() == end) {
            at++
            return
        }
        while (true) {
            item()
            space()
            if (peek() == end) break
            expect(',')
            space()
        }
        at++
    }

    private fun string(): String {
        expect('"')
        val value = StringBuilder()
        while (true) {
            val char = next()
            when {
                char == '"' -> break
                char == '\\' -> value.append(escaped())
                char < ' ' -> fail()
                else -> value.append(char)
            }
        }
        // Nur ueber \u erreichbar: Der Text selbst ist gueltiges UTF-8.
        if (runCatching { value.toString().encodeToByteArray(throwOnInvalidSequence = true) }.isFailure) fail()
        return value.toString()
    }

    private fun escaped(): Char = when (val char = next()) {
        '"', '\\', '/' -> char
        'b' -> '\b'
        'f' -> '\u000C'
        'n' -> '\n'
        'r' -> '\r'
        't' -> '\t'
        'u' -> {
            val digits = String(CharArray(4) { next() })
            if (!HEX.matches(digits)) fail()
            digits.toInt(16).toChar()
        }
        else -> fail()
    }

    private fun number(): JsonNumber {
        val match = NUMBER.matchAt(text, at) ?: fail()
        at += match.value.length
        return JsonNumber(match.value)
    }

    private fun <T> word(word: String, value: T): T {
        if (!text.startsWith(word, at)) fail()
        at += word.length
        return value
    }

    private fun space() {
        while (at < text.length && text[at] in " \t\r\n") at++
    }

    private fun peek(): Char = text.getOrNull(at) ?: fail()

    private fun next(): Char = peek().also { at++ }

    private fun expect(char: Char) {
        if (next() != char) fail()
    }

    private fun fail(): Nothing = throw JsonException()

    companion object {
        const val MAX_DEPTH: Int = 16
        private val HEX = Regex("[0-9a-fA-F]{4}")
        private val NUMBER = Regex("-?(0|[1-9][0-9]*+)(\\.[0-9]++)?([eE][+-]?[0-9]++)?")

        fun parse(bytes: ByteArray): Map<String, Any?> {
            val text = runCatching { bytes.decodeToString(throwOnInvalidSequence = true) }
                .getOrElse { throw JsonException() }
            return Json(text).document()
        }
    }
}
