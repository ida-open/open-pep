package io.github.pt9912.openpep.domain

import java.time.Instant

/** Prüfschlüssel eines Ausstellers; [confirmedAt] ist der letzte erfolgreiche Abruf bei der Schlüsselquelle. */
public class TrustedKeys(public val issuer: Issuer, keys: List<TrustedKey>, public val confirmedAt: Instant) {
    public val keys: List<TrustedKey> = keys.frozen()
}

/** Öffentlicher Schlüssel als SubjectPublicKeyInfo (X.509, DER), gebunden an genau einen Algorithmus. */
public class TrustedKey(public val id: String, public val algorithm: SignatureAlgorithm, encoded: ByteArray) {
    private val bytes: ByteArray = encoded.copyOf()

    public val encoded: ByteArray get() = bytes.copyOf()

    init {
        require(id.isNotBlank()) { "Die Schlüsselkennung darf nicht leer sein" }
        require(bytes.isNotEmpty()) { "Der Schlüssel darf nicht leer sein" }
    }
}

/** Zulässige Signaturalgorithmen (SPEC-024). Abgrenzung: `none` und symmetrische Verfahren sind nicht darstellbar. */
public enum class SignatureAlgorithm { RS256, PS256, ES256, ED25519 }
