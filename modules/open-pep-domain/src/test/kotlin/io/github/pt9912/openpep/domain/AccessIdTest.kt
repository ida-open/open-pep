package io.github.pt9912.openpep.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class AccessIdTest {
    @Test
    fun `behaelt den Wert`() {
        assertEquals("a-1", AccessId("a-1").value)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", " ", "\t"])
    fun `weist leere Werte ab`(value: String) {
        assertThrows(IllegalArgumentException::class.java) { AccessId(value) }
    }
}
