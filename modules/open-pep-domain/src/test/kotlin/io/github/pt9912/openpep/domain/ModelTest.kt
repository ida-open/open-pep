package io.github.pt9912.openpep.domain

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.text.Normalizer
import java.time.Instant

class ModelTest {
    private val now = Instant.parse("2027-01-01T12:00:00Z")
    private val call = Call("api.example", "GET", listOf("orders", "1"))
    private val context = SecurityContext(Principal(Issuer("i"), "p"), TenantId("t"), Validity(now.plusSeconds(60)))

    private fun route(vararg path: String, subtree: Boolean = false, entry: String = "api.example") =
        Route(entry, "GET", path.toList(), subtree, Resource("order"), Action("read"), TargetId("orders"))

    private fun scope(id: String, vararg routes: Route) = ProtectionScope(ScopeId(id), routes.toList())

    private fun request(call: Call = this.call, id: String = "a-1") = DecisionRequest(
        AccessId(id), context, ScopeId("s"), Resource("order"), Action("read"), TargetId("orders"), call,
    )

    private fun reason(authorization: Authorization) = (authorization as Authorization.Refused).reason

    @ParameterizedTest
    @ValueSource(
        strings = [".", "..", "a/b", "a\\b", "%2e", "a\u0000", "a\n", "...", "..;", "..;x=1", ".. ", " a", "a\u00a0",
            "\uff0e\uff0e", "a\uff0fb", "a\uff1b", "\u2025", "a\u2044b", "a\u2215b", "a\u29f8b",
            "a\u200b", "a\udb40\udc41"],
    )
    fun `mehrdeutiges Pfadsegment ist nicht darstellbar`(segment: String) {
        assertThrows(IllegalArgumentException::class.java) { Call("e", "GET", listOf("orders", segment)) }
        assertThrows(IllegalArgumentException::class.java) { route("orders", segment) }
    }

    @Test
    fun `kein Zeichen wird durch Normalisierung zum Trenner`() {
        val separators = setOf('.', '/', '\\', '%', ';')
        val accepted = (0x80..Character.MAX_CODE_POINT).map(Character::toString).filter { character ->
            listOf(Normalizer.Form.NFC, Normalizer.Form.NFKC)
                .any { form -> Normalizer.normalize(character, form).any { it in separators } }
        }.filter { runCatching { Call("e", "GET", listOf("a${it}b")) }.isSuccess }
        assertEquals(emptyList<String>(), accepted.map { "%X".format(it.codePointAt(0)) })
    }

    @Test
    fun `nicht kodierbares Segment ist nicht darstellbar`() {
        assertThrows(IllegalArgumentException::class.java) { Call("e", "GET", listOf("a\ud800")) }
    }

    @Test
    fun `gewoehnliche Segmente sind darstellbar`() {
        val path = listOf("v1.2", ".well-known", "Müller & Söhne", "a:b@c", "\uD83D\uDE00", "a..b")
        assertEquals(path, Call("e", "GET", path).path)
    }

    @Test
    fun `abschliessendes Trennzeichen und Name ohne Wert bleiben unterscheidbar`() {
        val slash = Call("api.example", "GET", listOf("orders", ""))
        assertNotEquals(Call("api.example", "GET", listOf("orders")), slash)
        assertFalse(route("orders").matches(slash))
        assertTrue(route("orders", "").matches(slash))
        assertTrue(route("orders", subtree = true).matches(slash))
        assertNotEquals(Attribute("flag", null), Attribute("flag", ""))
        listOf(listOf(""), listOf("", ""), listOf("a", "", "b"), listOf("a", "", "")).forEach { path ->
            assertThrows(IllegalArgumentException::class.java) { Call("e", "GET", path) }
        }
        assertThrows(IllegalArgumentException::class.java) { route("orders", "", subtree = true) }
    }

    @Test
    fun `leere Namen sind nicht darstellbar`() {
        listOf<(String) -> Any>(
            ::Issuer, ::TenantId, ::ScopeId, ::Resource, ::Action, ::TargetId, ::Credential,
            { Attribute(it, "v") }, { Principal(Issuer("i"), it) }, { Call(it, "GET", emptyList()) },
            { Call("e", it, emptyList()) }, { route(entry = it) },
            { TrustedKey(it, SignatureAlgorithm.ES256, byteArrayOf(1)) },
        ).forEach { create -> assertThrows(IllegalArgumentException::class.java) { create(" ") } }
        assertThrows(IllegalArgumentException::class.java) { scope("s") }
        assertThrows(IllegalArgumentException::class.java) { TrustedKey("k", SignatureAlgorithm.ES256, byteArrayOf()) }
    }

    @Test
    fun `genau eine Route ordnet den Aufruf zu`() {
        val scopes = ProtectionScopes(
            listOf(scope("a", route("orders", "1")), scope("b", route("users", subtree = true))),
        )
        assertEquals(ScopeId("a"), scopes.assign(call)?.scope)
        assertEquals(ScopeId("b"), scopes.assign(Call("api.example", "GET", listOf("users", "1", "x")))?.scope)
    }

    @Test
    fun `ohne passende Route gibt es keine Zuordnung`() {
        val scopes = ProtectionScopes(listOf(scope("a", route("orders"), route("users", "1", subtree = true))))
        assertNull(scopes.assign(call))
        assertNull(scopes.assign(Call("api.example", "GET", listOf("users"))))
        assertNull(scopes.assign(Call("api.example", "POST", listOf("orders"))))
        assertNull(scopes.assign(Call("other.example", "GET", listOf("orders"))))
        assertNull(scopes.assign(Call("api.example", "GET", listOf("Orders"))))
    }

    @Test
    fun `mehrere passende Routen ergeben keine Zuordnung`() {
        val wide = route("orders", subtree = true)
        assertNull(ProtectionScopes(listOf(scope("a", wide, route("orders", "1")))).assign(call))
        assertNull(ProtectionScopes(listOf(scope("a", wide), scope("b", route("orders", "1")))).assign(call))
    }

    @Test
    fun `doppelte Kennung eines Schutzbereichs wird abgewiesen`() {
        assertThrows(IllegalArgumentException::class.java) {
            ProtectionScopes(listOf(scope("a", route("x")), scope("a", route("y"))))
        }
    }

    @Test
    fun `gleiche Kennung bei zwei Ausstellern sind zwei Principals`() {
        assertNotEquals(Principal(Issuer("a"), "p"), Principal(Issuer("b"), "p"))
    }

    @Test
    fun `Erlaubnis fuer genau diese Anfrage gibt frei bis zum frueheren Ende`() {
        val long = request().authorize(Decision.Permit(request(), Validity(now.plusSeconds(99))), now)
        assertEquals(now.plusSeconds(60), (long as Authorization.Granted).release.validity.until)
        val short = request().authorize(Decision.Permit(request(), Validity(now.plusSeconds(5))), now)
        assertEquals(now.plusSeconds(5), (short as Authorization.Granted).release.validity.until)
        assertEquals(call, short.release.call)
    }

    @Test
    fun `Gueltigkeit endet mit dem Zeitpunkt selbst`() {
        val permit = Decision.Permit(request(), Validity(now))
        assertEquals(DenialReason.EXPIRED, reason(request().authorize(permit, now)))
        assertTrue(Validity(now).covers(now.minusNanos(1)))
    }

    @Test
    fun `Verbot und fremde Erlaubnis geben nicht frei`() {
        val validity = Validity(now.plusSeconds(9))
        assertEquals(DenialReason.FORBIDDEN, reason(request().authorize(Decision.Deny, now)))
        val attribute = listOf(Attribute("q", "1"))
        listOf(
            request(id = "a-2"),
            request(Call("api.example", "GET", listOf("orders", "2"))),
            request(Call("api.example", "GET", call.path, parameters = attribute)),
            request(Call("api.example", "GET", call.path, metadata = attribute)),
            request(Call("api.example", "PUT", call.path)),
            request(Call("other", "GET", call.path)),
            request().copy(resource = Resource("other")),
            request().copy(action = Action("other")),
            request().copy(target = TargetId("other")),
            request().copy(scope = ScopeId("other")),
            request().copy(context = context.copy(tenant = TenantId("other"))),
        ).forEach { foreign ->
            val answer = request().authorize(Decision.Permit(foreign, validity), now)
            assertEquals(DenialReason.DECISION_MISMATCH, reason(answer))
        }
    }

    @Test
    fun `der Aufruf aendert sich nach der Pruefung nicht`() {
        val path = mutableListOf("orders")
        val parameters = mutableListOf(Attribute("a", "1"))
        val metadata = mutableListOf(Attribute("b", "1"))
        val frozen = Call("e", "GET", path, parameters, metadata)
        path += ".."
        parameters.clear()
        metadata.clear()
        val expected = Call("e", "GET", listOf("orders"), listOf(Attribute("a", "1")), listOf(Attribute("b", "1")))
        assertEquals(expected, frozen)
        listOf(frozen.path, frozen.parameters, frozen.metadata).forEach {
            assertThrows(UnsupportedOperationException::class.java) { (it as MutableList<*>).clear() }
        }
    }

    @Test
    fun `Schutzbereiche und Schluessel aendern sich nach der Pruefung nicht`() {
        val path = mutableListOf("orders", "1")
        val routes = mutableListOf(Route("api.example", "GET", path, false, Resource("r"), Action("a"), TargetId("t")))
        val list = mutableListOf(ProtectionScope(ScopeId("a"), routes))
        val scopes = ProtectionScopes(list)
        val key = TrustedKey("k", SignatureAlgorithm.ES256, byteArrayOf(1))
        val keys = mutableListOf(key)
        val trusted = TrustedKeys(Issuer("i"), keys, now)
        path.clear()
        routes.clear()
        list.clear()
        keys.clear()
        assertEquals(ScopeId("a"), scopes.assign(call)?.scope)
        assertEquals(listOf(key), trusted.keys)
    }

    @Test
    fun `Steuerzeichen in Namen sind nicht darstellbar`() {
        listOf<(String) -> Any>(
            { Attribute(it, "v") }, { Call(it, "GET", emptyList()) }, { Call("e", it, emptyList()) },
            { route(entry = it) },
        ).forEach { create -> assertThrows(IllegalArgumentException::class.java) { create("a\r\nb") } }
    }

    @Test
    fun `der Schluessel aendert sich nicht`() {
        val bytes = byteArrayOf(1, 2)
        val key = TrustedKey("k", SignatureAlgorithm.ED25519, bytes)
        bytes[0] = 9
        key.encoded[1] = 9
        assertArrayEquals(byteArrayOf(1, 2), key.encoded)
    }

    @Test
    fun `Textformen nennen keine schuetzenswerten Werte`() {
        val attributes = listOf(Attribute("a", "geheim"))
        val marked = Call("e", "GET", listOf("geheim"), attributes, attributes)
        val person = context.copy(principal = Principal(Issuer("i"), "geheim"))
        val request = request(marked).copy(context = person)
        listOf(
            Credential("geheim"), Attribute("a", "geheim"), marked, person, request,
            Decision.Permit(request, Validity(now)),
        ).forEach { assertFalse("geheim" in it.toString(), it.toString()) }
    }
}
