package io.github.pt9912.openpep.adapterapi

import io.github.pt9912.openpep.domain.Evidence

/**
 * Nachweisablage (ARC-018). Zusage: [record] kehrt erst zurück, wenn [Evidence] dauerhaft liegt, sonst Ausnahme.
 * Grenze: Bis zum ersten Release ist der Port nicht stabil.
 */
public interface EvidencePort {
    public fun record(evidence: Evidence)
}
