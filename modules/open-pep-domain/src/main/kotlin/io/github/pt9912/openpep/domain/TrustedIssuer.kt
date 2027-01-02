package io.github.pt9912.openpep.domain

import java.time.Duration
import java.util.Collections

/**
 * Freigegebener Aussteller mit den Regeln für seine Access Tokens (LH-FA-02). [audience] ist die Zielgruppe, die jedes
 * Token nennen muss; [requiredClaims] verlangt Claims zusätzlich zu den immer erforderlichen.
 *
 * Zusage: Die Grenzen aus LH-QA-03 lassen sich verschärfen, nicht lockern. [keyTrust] ist die Zeit, in der Schlüssel
 * nach ihrer letzten Bestätigung durch die Schlüsselquelle gelten.
 */
public class TrustedIssuer(
    public val issuer: Issuer,
    public val audience: String,
    public val tokenType: TokenType,
    algorithms: Set<SignatureAlgorithm> = SignatureAlgorithm.entries.toSet(),
    requiredClaims: Set<String> = emptySet(),
    public val maxLifetime: Duration = MAX_LIFETIME,
    public val clockSkew: Duration = MAX_CLOCK_SKEW,
    public val keyTrust: Duration = MAX_KEY_TRUST,
) {
    public val algorithms: Set<SignatureAlgorithm> = Collections.unmodifiableSet(LinkedHashSet(algorithms))
    public val requiredClaims: Set<String> = Collections.unmodifiableSet(LinkedHashSet(requiredClaims))

    init {
        require(audience.isNotBlank()) { "Die Zielgruppe darf nicht leer sein" }
        require(this.algorithms.isNotEmpty()) { "Ein Aussteller braucht mindestens einen Algorithmus" }
        require(maxLifetime > Duration.ZERO && maxLifetime <= MAX_LIFETIME) { "Token-Lebensdauer außerhalb der Grenze" }
        require(!clockSkew.isNegative && clockSkew <= MAX_CLOCK_SKEW) { "Uhrabweichung außerhalb der Grenze" }
        require(keyTrust > Duration.ZERO && keyTrust <= MAX_KEY_TRUST) { "Schlüsselvertrauen außerhalb der Grenze" }
    }

    public companion object {
        public val MAX_LIFETIME: Duration = Duration.ofMinutes(15)
        public val MAX_CLOCK_SKEW: Duration = Duration.ofSeconds(5)
        public val MAX_KEY_TRUST: Duration = Duration.ofHours(1)
    }
}

/** Alle freigegebenen Aussteller einer Komposition. Zusage: Jeder kommt einmal vor. */
public class TrustedIssuers(issuers: List<TrustedIssuer>) {
    private val issuers: Map<Issuer, TrustedIssuer> = issuers.associateBy { it.issuer }

    init {
        require(this.issuers.size == issuers.size) { "Doppelter Aussteller" }
    }

    public fun find(issuer: Issuer): TrustedIssuer? = issuers[issuer]
}

/** Woran ein Access Token dieses Ausstellers zu erkennen ist; ein ID-Token trägt das Merkmal nicht (LH-FA-02). */
public sealed interface TokenType {
    /** Medientyp im Header `typ`, etwa `at+jwt`; Groß- und Kleinschreibung und `application/` zählen nicht. */
    public data class Header(public val value: String) : TokenType {
        init {
            require(value.isNotBlank()) { "Die Token-Art darf nicht leer sein" }
            require(!matches("JWT")) { "JWT unterscheidet Access Tokens nicht von ID-Tokens" }
        }

        public fun matches(type: String): Boolean = mediaType(type) == mediaType(value)

        private fun mediaType(text: String): String = text.lowercase().removePrefix("application/")
    }

    /** Claim mit festem Wert, etwa `typ` mit `Bearer` bei Keycloak. */
    public data class Claim(public val name: String, public val value: String) : TokenType {
        init {
            require(name.isNotBlank() && value.isNotBlank()) { "Die Token-Art darf nicht leer sein" }
        }
    }
}
