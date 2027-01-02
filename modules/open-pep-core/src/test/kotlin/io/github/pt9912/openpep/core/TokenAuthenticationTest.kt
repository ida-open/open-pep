package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.adapterapi.TrustAnchorPort
import io.github.pt9912.openpep.domain.Credential
import io.github.pt9912.openpep.domain.Issuer
import io.github.pt9912.openpep.domain.Principal
import io.github.pt9912.openpep.domain.SecurityContext
import io.github.pt9912.openpep.domain.SignatureAlgorithm
import io.github.pt9912.openpep.domain.TokenType
import io.github.pt9912.openpep.domain.TrustedIssuer
import io.github.pt9912.openpep.domain.TrustedIssuers
import io.github.pt9912.openpep.domain.TrustedKey
import io.github.pt9912.openpep.domain.TrustedKeys
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigInteger
import java.security.AlgorithmParameters
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.ECPoint
import java.security.spec.ECPublicKeySpec
import java.security.spec.MGF1ParameterSpec
import java.security.spec.PSSParameterSpec
import java.time.Duration
import java.time.Instant
import java.util.Base64

/** Jeder Fall ändert genau eine Angabe eines sonst gültigen Tokens (LH-FA-02, LH-FA-02.a). */
class TokenAuthenticationTest {
    private val now = Instant.ofEpochSecond(1_800_000_000)
    private val issuer = Issuer("https://idp.example")
    private val principal = Principal(issuer, "alice")
    private val asked = mutableListOf<Issuer>()
    private var confirmedAt = now
    private var keys = SignatureAlgorithm.entries.map { TestTokens.key(it) }
    private var keysOf: (Issuer) -> TrustedKeys = { TrustedKeys(it, keys, confirmedAt) }
    private var trusted = trusted()

    private fun trusted(
        type: TokenType = TokenType.Header("at+jwt"),
        algorithms: Set<SignatureAlgorithm> = SignatureAlgorithm.entries.toSet(),
        required: Set<String> = emptySet(),
        maxLifetime: Duration = Duration.ofMinutes(15),
        clockSkew: Duration = Duration.ofSeconds(5),
        keyTrust: Duration = Duration.ofHours(1),
    ) = TrustedIssuer(issuer, "orders", type, algorithms, required, maxLifetime, clockSkew, keyTrust)

    private fun authenticate(token: String): SecurityContext? {
        val anchors = object : TrustAnchorPort {
            override fun keys(issuer: Issuer): TrustedKeys {
                asked += issuer
                return keysOf(issuer)
            }
        }
        return TokenAuthentication(TrustedIssuers(listOf(trusted)), anchors).authenticate(Credential(token)) { now }
    }

    private fun header(vararg change: Pair<String, String?>) =
        change(mapOf("alg" to "\"ES256\"", "typ" to "\"at+jwt\"", "kid" to "\"ES256\""), change)

    private fun claims(vararg change: Pair<String, String?>) = change(
        mapOf(
            "iss" to "\"https://idp.example\"", "sub" to "\"alice\"", "aud" to "\"orders\"",
            "iat" to "1800000000", "exp" to "1800000600",
        ),
        change,
    )

    /** Null entfernt eine Angabe. */
    private fun change(valid: Map<String, String>, change: Array<out Pair<String, String?>>): String =
        (valid + change).filterValues { it != null }
            .entries.joinToString(",", "{", "}") { "\"${it.key}\":${it.value}" }

    private fun token(
        header: String = header(),
        claims: String = claims(),
        algorithm: SignatureAlgorithm = SignatureAlgorithm.ES256,
    ) = TestTokens.sign(header, claims, algorithm)

    private fun accepted(vararg change: Pair<String, String?>) =
        assertNotNull(authenticate(token(claims = claims(*change))), change.toList().toString())

    private fun rejected(vararg change: Pair<String, String?>) =
        assertNull(authenticate(token(claims = claims(*change))), change.toList().toString())

    @Test
    fun `gueltige Tokens ergeben den Principal fuer jeden Algorithmus`() {
        SignatureAlgorithm.entries.forEach {
            val name = if (it == SignatureAlgorithm.ED25519) "EdDSA" else it.name
            val token = token(header("alg" to "\"$name\"", "kid" to "\"${it.name}\""), algorithm = it)
            val context = checkNotNull(authenticate(token)) { it.name }
            assertEquals(principal, context.principal)
            assertEquals(now.plusSeconds(605), context.validity.until)
            assertNull(context.tenant)
        }
    }

    @Test
    fun `das Beispiel aus RFC 7515 A 3 wird bestaetigt`() {
        val curve = AlgorithmParameters.getInstance("EC").apply { init(ECGenParameterSpec("secp256r1")) }
            .getParameterSpec(ECParameterSpec::class.java)
        fun number(text: String) = BigInteger(1, Base64.getUrlDecoder().decode(text))
        val point = ECPoint(
            number("f83OJ3D2xF1Bg8vub9tLe1gHMzV76e8Tus9uPHvRVEU"),
            number("x_FEzRu9m36HLN_tue659LNpXW6pCyStikYjKIWI5a0"),
        )
        val public = KeyFactory.getInstance("EC").generatePublic(ECPublicKeySpec(point, curve))
        val key = TrustedKey("k", SignatureAlgorithm.ES256, public.encoded)
        val content = "eyJhbGciOiJFUzI1NiJ9.eyJpc3MiOiJqb2UiLA0KICJleHAiOjEzMDA4MTkzODAsDQogImh0dHA6Ly9leGFt" +
            "cGxlLmNvbS9pc19yb290Ijp0cnVlfQ"
        val signature = Base64.getUrlDecoder()
            .decode("DtEhU3ljbEg8L38VWAfUAqOyKAM6-Xx-F4GawxaepmXFCgfTjDxw5djxLa8ISlSApmWQxfKTUJqPP3-Kg6NU1Q")
        assertTrue(TokenSignature.verify(key, content.encodeToByteArray(), signature))
    }

    @Test
    fun `eine fehlende oder falsche Signatur wird abgewiesen`() {
        val (header, claims, signature) = token().split('.')
        val other = TestTokens.encode(claims("sub" to "\"mallory\"").encodeToByteArray())
        assertNull(authenticate("$header.$other.$signature"))
        assertNull(authenticate("$header.$claims."))
        assertNull(authenticate("$header.$claims"))
        assertNull(authenticate("$header.$claims.$signature.$signature"))
        assertNull(authenticate("$header.$claims.${TestTokens.encode(ByteArray(64))}"))
        assertNull(authenticate("$header.$claims.${TestTokens.encode(ByteArray(63))}"))
        assertNull(authenticate("$header.$claims.$signature=="))
        assertNull(authenticate(" $header.$claims.$signature"))
        keys = listOf(TrustedKey("ES256", SignatureAlgorithm.ES256, TestTokens.otherEcKey.public.encoded))
        assertNull(authenticate("$header.$claims.$signature"))
    }

    @Test
    fun `eine zweite Schreibweise derselben Bytes wird abgewiesen`() {
        // 64 Bytes lassen vier Bits des letzten Zeichens ungenutzt; gueltig ist allein das mit Nullen.
        val token = token()
        val alphabet = ('A'..'Z') + ('a'..'z') + ('0'..'9') + '-' + '_'
        val variant = token.dropLast(1) + alphabet[alphabet.indexOf(token.last()) + 1]
        assertNotNull(authenticate(token))
        assertNull(authenticate(variant))
    }

    @Test
    fun `unzulaessige Algorithmen werden ohne Abruf abgewiesen`() {
        listOf("none", "None", "HS256", "RS512", "es256", "").forEach {
            assertNull(authenticate(token(header("alg" to "\"$it\""))), it)
        }
        assertNull(authenticate(token(header("alg" to null))))
        trusted = trusted(algorithms = setOf(SignatureAlgorithm.PS256))
        assertNull(authenticate(token()))
        assertEquals(emptyList<Issuer>(), asked)
    }

    @Test
    fun `ein Schluessel gilt nur fuer seinen Algorithmus`() {
        val header = header("alg" to "\"PS256\"", "kid" to "\"RS256\"")
        assertNull(authenticate(token(header, algorithm = SignatureAlgorithm.RS256)))
    }

    @Test
    fun `ein nicht freigegebener Aussteller loest keinen Abruf aus`() {
        listOf("\"https://evil.example\"", "\"https://idp.example/\"", "[\"https://idp.example\"]", "\" \"", null)
            .forEach { rejected("iss" to it) }
        assertEquals(emptyList<Issuer>(), asked)
    }

    @Test
    fun `nur vertrauenswuerdige Schluessel werden akzeptiert`() {
        val token = token()
        keys = keys.filter { it.id != "ES256" }
        assertNull(authenticate(token))
        keys = keys + TrustedKey("neu", SignatureAlgorithm.ES256, TestTokens.otherEcKey.public.encoded)
        assertNull(authenticate(token))
        keys = List(2) { TestTokens.key(SignatureAlgorithm.ES256) }
        assertNull(authenticate(token))
    }

    @Test
    fun `beim Schluesselwechsel gilt jeder Schluessel bis zu seinem Rueckzug`() {
        val old = token()
        val new = TestTokens.sign(
            header("kid" to "\"neu\""), claims(), SignatureAlgorithm.ES256, TestTokens.otherEcKey,
        )
        val newKey = TrustedKey("neu", SignatureAlgorithm.ES256, TestTokens.otherEcKey.public.encoded)
        keys = listOf(TestTokens.key(SignatureAlgorithm.ES256), newKey)
        assertNotNull(authenticate(old))
        assertNotNull(authenticate(new))
        keys = listOf(newKey)
        assertNull(authenticate(old))
        assertNotNull(authenticate(new))
    }

    @Test
    fun `ohne Schluesselkennung wird das Token abgewiesen`() {
        listOf(null, "\"\"", "1").forEach { assertNull(authenticate(token(header("kid" to it))), it) }
        keys = listOf(TestTokens.key(SignatureAlgorithm.ES256))
        assertNull(authenticate(token(header("kid" to null))))
        assertNull(authenticate(token(header("kid" to "\"unbekannt\""))))
    }

    @Test
    fun `Claims entscheiden erst nach der Wahl des Schluessels`() {
        // Der Grund zeigt die Reihenfolge: Ohne nutzbaren Schluessel ist das Token nicht pruefbar, nicht ungueltig.
        confirmedAt = now.minus(Duration.ofHours(1))
        assertThrows(Exception::class.java) { rejected("aud" to "\"users\"") }
    }

    @Test
    fun `ohne nutzbaren Vertrauensanker ist das Token nicht pruefbar`() {
        fun unavailable() = assertThrows(Exception::class.java) { authenticate(token()) }
        confirmedAt = now.minus(Duration.ofHours(1)).plusSeconds(1)
        assertNotNull(authenticate(token()))
        confirmedAt = now.minus(Duration.ofHours(1))
        unavailable()
        confirmedAt = now.plusSeconds(5)
        assertNotNull(authenticate(token()))
        confirmedAt = now.plusSeconds(6)
        unavailable()
        confirmedAt = now
        keysOf = { TrustedKeys(Issuer("other"), keys, now) }
        unavailable()
        keysOf = { error("nicht erreichbar") }
        unavailable()
    }

    @Test
    fun `eine kleinere Uhrabweichung gilt ueberall`() {
        trusted = trusted(clockSkew = Duration.ofSeconds(1))
        assertEquals(now.plusSeconds(601), authenticate(token())?.validity?.until)
        accepted("iat" to "1800000001")
        rejected("iat" to "1800000002")
        rejected("nbf" to "1800000002")
        rejected("iat" to "1799999400", "exp" to "1799999999")
        confirmedAt = now.plusSeconds(1)
        assertNotNull(authenticate(token()))
        confirmedAt = now.plusSeconds(2)
        assertThrows(Exception::class.java) { authenticate(token()) }
    }

    @Test
    fun `ein kuerzeres Vertrauen in Schluessel gilt`() {
        trusted = trusted(keyTrust = Duration.ofMinutes(5))
        confirmedAt = now.minusSeconds(299)
        assertNotNull(authenticate(token()))
        confirmedAt = now.minusSeconds(300)
        assertThrows(Exception::class.java) { authenticate(token()) }
    }

    @Test
    fun `schwache und fremde Schluessel der Quelle gelten als nicht nutzbar`() {
        fun unavailable(algorithm: SignatureAlgorithm, encoded: ByteArray) {
            keys = listOf(TrustedKey("k", algorithm, encoded))
            val token = token(header("alg" to "\"$algorithm\"", "kid" to "\"k\""), algorithm = algorithm)
            assertThrows(Exception::class.java) { authenticate(token) }
        }
        val short = KeyPairGenerator.getInstance("RSA").apply { initialize(1024) }.generateKeyPair()
        unavailable(SignatureAlgorithm.RS256, short.public.encoded)
        val curve = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp384r1")) }
        unavailable(SignatureAlgorithm.ES256, curve.generateKeyPair().public.encoded)
        unavailable(SignatureAlgorithm.ES256, byteArrayOf(1))
    }

    @Test
    fun `ein ID-Token ist kein Access Token`() {
        listOf("\"JWT\"", "\"id_token\"", "1", null).forEach { assertNull(authenticate(token(header("typ" to it)))) }
        assertNotNull(authenticate(token(header("typ" to "\"application/AT+JWT\""))))
        trusted = trusted(TokenType.Claim("typ", "Bearer"))
        rejected()
        rejected("typ" to "\"ID\"")
        accepted("typ" to "\"Bearer\"")
    }

    @Test
    fun `die Zielgruppe muss genannt sein`() {
        listOf("\"users\"", "\"Orders\"", "[]", "[\"users\"]", "[[\"orders\"]]", "{\"orders\":1}", "null", null)
            .forEach { rejected("aud" to it) }
        accepted("aud" to "[\"users\",\"orders\"]")
    }

    @Test
    fun `fehlende erforderliche Claims werden abgewiesen`() {
        listOf("sub", "iat", "exp").forEach { name ->
            listOf(null, "null", "\"\"", "true").forEach { rejected(name to it) }
        }
        trusted = trusted(required = setOf("azp"))
        rejected()
        rejected("azp" to "null")
        accepted("azp" to "\"client\"")
    }

    @Test
    fun `die Zeitgrenzen gelten einschliesslich der Uhrabweichung`() {
        accepted("iat" to "1799999400", "exp" to "1799999996")
        accepted("iat" to "1799999400", "exp" to "1799999995.5")
        rejected("iat" to "1799999400", "exp" to "1799999995")
        accepted("iat" to "1800000005")
        rejected("iat" to "1800000006")
        rejected("iat" to "1800000006", "nbf" to "1800000000")
        accepted("nbf" to "1800000005")
        rejected("nbf" to "1800000006")
        rejected("nbf" to "\"1800000000\"")
        rejected("nbf" to "null")
    }

    @Test
    fun `die Lebensdauer ist begrenzt`() {
        accepted("exp" to "1800000900")
        rejected("exp" to "1800000900.000000001")
        rejected("exp" to "1800000000")
        trusted = trusted(maxLifetime = Duration.ofMinutes(5))
        rejected()
    }

    @Test
    fun `unbrauchbare Zahlen kosten nichts und werden abgewiesen`() {
        listOf("-1", "1e999999999", "1e-999999999", "0e-999999999", "253402300800", "9".repeat(9000), "1e99999999999")
            .forEach { rejected("exp" to it) }
        accepted("exp" to "1.8000006e9")
    }

    @Test
    fun `unverstandene Erweiterungen und doppelte Angaben werden abgewiesen`() {
        assertNull(authenticate(token(header("crit" to "[\"b64\"]", "b64" to "false"))))
        assertNull(authenticate(token(claims = claims().dropLast(1) + ",\"sub\":\"mallory\"}")))
        assertNull(authenticate(token(claims = "[]")))
        assertNull(authenticate("x"))
        assertNull(authenticate("a.b.c"))
    }

    @Test
    fun `die Grenzen eines Ausstellers lassen sich nicht lockern`() {
        fun refused(build: () -> Any) = assertThrows(IllegalArgumentException::class.java) { build() }
        val type = TokenType.Header("at+jwt")
        fun issuer(lifetime: Long = 900, skew: Long = 5, trust: Long = 3600) = TrustedIssuer(
            issuer, "orders", type, maxLifetime = Duration.ofSeconds(lifetime), clockSkew = Duration.ofSeconds(skew),
            keyTrust = Duration.ofSeconds(trust),
        )
        issuer()
        listOf<() -> Any>(
            { issuer(lifetime = 901) }, { issuer(lifetime = 0) }, { issuer(skew = 6) }, { issuer(skew = -1) },
            { issuer(trust = 3601) }, { issuer(trust = 0) }, { trusted(algorithms = emptySet()) },
            { TrustedIssuer(issuer, " ", type) }, { TokenType.Header("jwt") }, { TokenType.Header("application/JWT") },
            { TokenType.Claim("typ", "") }, { TrustedIssuers(listOf(trusted, trusted())) },
        ).forEach { refused(it) }
    }
}

/** Stellt Tokens mit frisch erzeugten Schlüsseln aus; die Kennung eines Schlüssels ist der Name des Algorithmus. */
internal object TestTokens {
    private val pairs: Map<SignatureAlgorithm, KeyPair> = SignatureAlgorithm.entries.associateWith {
        when (it) {
            SignatureAlgorithm.RS256, SignatureAlgorithm.PS256 ->
                KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
            SignatureAlgorithm.ES256 -> ec()
            SignatureAlgorithm.ED25519 -> KeyPairGenerator.getInstance("Ed25519").generateKeyPair()
        }
    }
    val otherEcKey: KeyPair = ec()

    private fun ec() =
        KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }.generateKeyPair()

    fun key(algorithm: SignatureAlgorithm) =
        TrustedKey(algorithm.name, algorithm, pairs.getValue(algorithm).public.encoded)

    fun encode(bytes: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)

    fun sign(
        header: String,
        claims: String,
        algorithm: SignatureAlgorithm,
        pair: KeyPair = pairs.getValue(algorithm),
    ): String {
        val content = encode(header.encodeToByteArray()) + "." + encode(claims.encodeToByteArray())
        val signer = when (algorithm) {
            SignatureAlgorithm.RS256 -> Signature.getInstance("SHA256withRSA")
            SignatureAlgorithm.PS256 -> Signature.getInstance("RSASSA-PSS").apply {
                setParameter(PSSParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, 32, 1))
            }
            SignatureAlgorithm.ES256 -> Signature.getInstance("SHA256withECDSAinP1363Format")
            SignatureAlgorithm.ED25519 -> Signature.getInstance("Ed25519")
        }
        signer.initSign(pair.private)
        signer.update(content.encodeToByteArray())
        return content + "." + encode(signer.sign())
    }
}
