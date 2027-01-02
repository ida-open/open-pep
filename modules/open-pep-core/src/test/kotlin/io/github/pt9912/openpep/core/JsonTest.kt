package io.github.pt9912.openpep.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class JsonTest {
    private fun parse(text: String) = Json.parse(text.encodeToByteArray())

    private fun nested(depth: Int) = "{\"a\":".repeat(depth) + "1" + "}".repeat(depth)

    @Test
    fun `gueltige Objekte werden vollstaendig gelesen`() {
        val text = """ { "a" : "x\"\\\/\b\f\n\r\t\u00e4\ud83d\ude00" , "b":[1,-0.5e+3,true,false,null,{}],"c":[] } """
        assertEquals(
            mapOf(
                "a" to "x\"\\/\b\u000C\n\r\tä😀",
                "b" to listOf(JsonNumber("1"), JsonNumber("-0.5e+3"), true, false, null, emptyMap<String, Any?>()),
                "c" to emptyList<Any?>(),
            ),
            parse(text),
        )
        assertEquals(emptyMap<String, Any?>(), parse("{}"))
        parse(nested(Json.MAX_DEPTH - 1))
    }

    @Test
    fun `mehrdeutige und ungueltige Dokumente sind ein Fehler`() {
        val invalid = listOf(
            "", " ", "1", "[]", "\"a\"", "null", "{", "{\"a\"", "{\"a\":", "{\"a\":1", "{\"a\":1,}", "{,}", "{a:1}",
            "{'a':1}", "{\"a\":1}x", "{\"a\":1}{}", "{\"a\":1,\"a\":1}", "{\"a\":1,\"\\u0061\":2}", "{\"a\":[1,]}",
            "{\"a\":[1 2]}", "{\"a\":01}", "{\"a\":+1}", "{\"a\":1.}", "{\"a\":.5}", "{\"a\":1e}", "{\"a\":NaN}",
            "{\"a\":tru}", "{\"a\":truex}", "{\"a\":\"\\x\"}", "{\"a\":\"\\u12\"}", "{\"a\":\"\\u+123\"}",
            "{\"a\":\"\\ud800\"}", "{\"a\":\"\\ude00\\ud83d\"}", "{\"a\":\"\n\"}", "{\"a\":\"x}", "{/**/}",
            "\uFEFF{}", "\u00A0{}", nested(Json.MAX_DEPTH + 1),
        )
        invalid.forEach { assertThrows(JsonException::class.java, { parse(it) }, it) }
        val slash = byteArrayOf(0xC0.toByte(), 0xAF.toByte())
        val overlong = "{\"a\":\"".encodeToByteArray() + slash + "\"}".encodeToByteArray()
        assertThrows(JsonException::class.java) { Json.parse(overlong) }
    }
}
