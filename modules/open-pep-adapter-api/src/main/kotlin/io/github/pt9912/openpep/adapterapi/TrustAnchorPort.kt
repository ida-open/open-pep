package io.github.pt9912.openpep.adapterapi

import io.github.pt9912.openpep.domain.Issuer
import io.github.pt9912.openpep.domain.TrustedKeys

/**
 * Vertrauensanker (ARC-013): Prüfschlüssel eines freigegebenen Ausstellers; eine Ausnahme, wenn sie fehlen.
 * Grenze: Bis zum ersten Release ist der Port nicht stabil.
 */
public interface TrustAnchorPort {
    public fun keys(issuer: Issuer): TrustedKeys
}
