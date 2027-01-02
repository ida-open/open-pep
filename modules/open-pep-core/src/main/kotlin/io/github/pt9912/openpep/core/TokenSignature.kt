package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.domain.SignatureAlgorithm
import io.github.pt9912.openpep.domain.TrustedKey
import java.math.BigInteger
import java.security.KeyFactory
import java.security.PublicKey
import java.security.Signature
import java.security.SignatureException
import java.security.interfaces.ECPublicKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.MGF1ParameterSpec
import java.security.spec.PSSParameterSpec
import java.security.spec.X509EncodedKeySpec

/**
 * Signaturprüfung mit der Kryptografie des JDK (SPEC-024). Falsch heißt: Die Signatur passt nicht. Eine Ausnahme heißt:
 * Der Schlüssel der Schlüsselquelle ist nicht brauchbar, auch ein RSA-Schlüssel unter 2048 Bit oder eine andere Kurve.
 */
internal object TokenSignature {
    private const val MIN_RSA_BITS = 2048

    /** Ordnung der Kurve P-256. */
    private val P256 = BigInteger("ffffffff00000000ffffffffffffffffbce6faada7179e84f3b9cac2fc632551", 16)

    /** Algorithmus zum Header `alg`; null, wenn er nicht zulässig ist. */
    fun algorithm(name: String): SignatureAlgorithm? = when (name) {
        "RS256" -> SignatureAlgorithm.RS256
        "PS256" -> SignatureAlgorithm.PS256
        "ES256" -> SignatureAlgorithm.ES256
        "EdDSA" -> SignatureAlgorithm.ED25519
        else -> null
    }

    fun verify(key: TrustedKey, content: ByteArray, signature: ByteArray): Boolean {
        val verifier = verifier(key.algorithm)
        verifier.initVerify(publicKey(key))
        verifier.update(content)
        return try {
            verifier.verify(signature)
        } catch (_: SignatureException) {
            false
        }
    }

    private fun verifier(algorithm: SignatureAlgorithm): Signature = when (algorithm) {
        SignatureAlgorithm.RS256 -> Signature.getInstance("SHA256withRSA")
        SignatureAlgorithm.PS256 -> Signature.getInstance("RSASSA-PSS").apply {
            setParameter(PSSParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, 32, 1))
        }
        SignatureAlgorithm.ES256 -> Signature.getInstance("SHA256withECDSAinP1363Format")
        SignatureAlgorithm.ED25519 -> Signature.getInstance("Ed25519")
    }

    private fun publicKey(key: TrustedKey): PublicKey {
        val family = when (key.algorithm) {
            SignatureAlgorithm.RS256, SignatureAlgorithm.PS256 -> "RSA"
            SignatureAlgorithm.ES256 -> "EC"
            SignatureAlgorithm.ED25519 -> "Ed25519"
        }
        val public = KeyFactory.getInstance(family).generatePublic(X509EncodedKeySpec(key.encoded))
        check(public !is RSAPublicKey || public.modulus.bitLength() >= MIN_RSA_BITS) { "RSA-Schlüssel zu kurz" }
        check(public !is ECPublicKey || public.params.order == P256) { "Der EC-Schlüssel liegt nicht auf P-256" }
        return public
    }
}
