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
import io.github.pt9912.openpep.domain.Validity
import java.math.BigDecimal
import java.time.Duration
import java.time.Instant
import java.util.Base64

/**
 * Prüft signierte JWT-Access-Tokens (LH-FA-02.a). Zusage: Nur ein freigegebener Aussteller löst einen Abruf beim
 * Vertrauensanker aus, und vor der Signatur dienen Angaben des Tokens nur der Wahl von Aussteller und Schlüssel. Die
 * Gültigkeit endet mit dem Token zuzüglich der zulässigen Uhrabweichung (LH-FA-12).
 *
 * Grenze: Der Mandant bleibt leer. Einen unbekannten Schlüssel weist die Prüfung ab; ob die Schlüsselquelle deshalb neu
 * abgefragt wird, entscheidet der Adapter. Die Länge eines Tokens begrenzt der Driving Adapter (SPEC-015).
 */
internal class TokenAuthentication(
    private val issuers: TrustedIssuers,
    private val anchors: TrustAnchorPort,
) : Authentication {
    override fun authenticate(credential: Credential, now: () -> Instant): SecurityContext? =
        try {
            val token = Token.read(credential.value)
            val trusted = issuers.find(token.issuer) ?: throw InvalidToken()
            if (token.algorithm !in trusted.algorithms) throw InvalidToken()
            val key = key(trusted, token, now)
            if (!TokenSignature.verify(key, token.content, token.signature)) throw InvalidToken()
            context(trusted, token, now())
        } catch (_: InvalidToken) {
            null
        } catch (_: JsonException) {
            null
        }

    /** Eine Ausnahme außer [InvalidToken] heißt: Der Vertrauensanker ist nicht nutzbar. */
    private fun key(trusted: TrustedIssuer, token: Token, now: () -> Instant): TrustedKey {
        val keys = anchors.keys(trusted.issuer)
        val time = now()
        check(keys.issuer == trusted.issuer) { "Schlüssel eines anderen Ausstellers" }
        check(keys.confirmedAt <= time.plus(trusted.clockSkew)) { "Bestätigung der Schlüssel liegt in der Zukunft" }
        check(time < keys.confirmedAt.plus(trusted.keyTrust)) { "Bestätigung der Schlüssel ist zu alt" }
        return keys.keys.filter { it.id == token.keyId && it.algorithm == token.algorithm }.singleOrNull()
            ?: throw InvalidToken()
    }

    private fun context(trusted: TrustedIssuer, token: Token, now: Instant): SecurityContext {
        val claims = token.claims
        if (!isAccessToken(trusted.tokenType, token)) throw InvalidToken()
        if (trusted.audience !in audiences(claims["aud"])) throw InvalidToken()
        if (trusted.requiredClaims.any { claims[it] == null }) throw InvalidToken()
        val issued = time(claims["iat"])
        val expires = time(claims["exp"])
        val begins = if ("nbf" in claims) time(claims["nbf"]) else issued
        val lifetime = Duration.between(issued, expires)
        if (lifetime <= Duration.ZERO || lifetime > trusted.maxLifetime) throw InvalidToken()
        if (maxOf(issued, begins) > now.plus(trusted.clockSkew)) throw InvalidToken()
        val validity = Validity(expires.plus(trusted.clockSkew))
        if (!validity.covers(now)) throw InvalidToken()
        return SecurityContext(Principal(trusted.issuer, text(claims["sub"])), tenant = null, validity)
    }

    private fun isAccessToken(type: TokenType, token: Token): Boolean = when (type) {
        is TokenType.Claim -> token.claims[type.name] == type.value
        is TokenType.Header -> (token.header["typ"] as? String)?.let(type::matches) ?: false
    }

    private fun audiences(claim: Any?): List<Any?> = if (claim is List<*>) claim else listOf(claim)

    private fun time(claim: Any?): Instant {
        val text = (claim as? JsonNumber)?.text?.takeIf { it.length <= MAX_TIME_LENGTH } ?: throw InvalidToken()
        val seconds = runCatching { BigDecimal(text) }.getOrElse { throw InvalidToken() }
        // Die Grenze des Exponenten steht vor jeder Rechnung: 1e-999999999 braucht ausgerechnet sehr viel Speicher.
        if (seconds.scale() !in -MAX_TIME_DIGITS..NANO_DIGITS) throw InvalidToken()
        if (seconds.signum() < 0 || seconds > MAX_TIME) throw InvalidToken()
        val whole = seconds.toLong()
        return Instant.ofEpochSecond(whole, (seconds - BigDecimal(whole)).movePointRight(NANO_DIGITS).toLong())
    }

    /** Ein Token in der kompakten Form `header.payload.signature`; alle Angaben sind ungeprüft. */
    private class Token(
        val header: Map<String, Any?>,
        val claims: Map<String, Any?>,
        val content: ByteArray,
        val signature: ByteArray,
    ) {
        val algorithm: SignatureAlgorithm = TokenSignature.algorithm(text(header["alg"])) ?: throw InvalidToken()
        val keyId: String = text(header["kid"])
        val issuer: Issuer = Issuer(text(claims["iss"]))

        init {
            // crit nennt Erweiterungen, die ein Empfaenger verstehen muss; diese Pruefung kennt keine.
            if ("crit" in header) throw InvalidToken()
        }

        companion object {
            fun read(value: String): Token {
                val parts = value.split('.')
                if (parts.size != 3) throw InvalidToken()
                val (header, claims, signature) = parts.map(::decode)
                val content = value.substringBeforeLast('.').encodeToByteArray()
                return Token(Json.parse(header), Json.parse(claims), content, signature)
            }

            /** Base64url ohne Füllzeichen; jede andere Schreibweise derselben Bytes ist ungültig. */
            private fun decode(part: String): ByteArray {
                val bytes = runCatching { Base64.getUrlDecoder().decode(part) }.getOrElse { throw InvalidToken() }
                if (Base64.getUrlEncoder().withoutPadding().encodeToString(bytes) != part) throw InvalidToken()
                return bytes
            }
        }
    }

    private class InvalidToken : RuntimeException(null, null, false, false)

    private companion object {
        const val MAX_TIME_LENGTH = 32
        const val MAX_TIME_DIGITS = 12
        const val NANO_DIGITS = 9

        /** Ende des Jahres 9999. */
        val MAX_TIME: BigDecimal = BigDecimal(253_402_300_799)

        fun text(value: Any?): String = (value as? String)?.takeIf { it.isNotBlank() } ?: throw InvalidToken()
    }
}
