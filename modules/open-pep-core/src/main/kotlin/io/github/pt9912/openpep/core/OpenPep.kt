package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.adapterapi.DecisionPort
import io.github.pt9912.openpep.adapterapi.EvidencePort
import io.github.pt9912.openpep.adapterapi.TargetPort
import io.github.pt9912.openpep.adapterapi.TimePort
import io.github.pt9912.openpep.adapterapi.TrustAnchorPort
import io.github.pt9912.openpep.api.AccessPort
import io.github.pt9912.openpep.domain.ProtectionScopes

/** Verbindet das Hexagon mit den Driven Adaptern einer Komposition. */
public object OpenPep {
    /**
     * Zusage: Jeder Port ist Pflicht, und keine Prüfung ist abwählbar (LH-RB-06).
     * Grenze: Das Modul enthält keine Tokenprüfung; der gelieferte Port verweigert deshalb jeden Zugriff und ruft
     * [trustAnchors] nicht auf.
     */
    public fun accessPort(
        scopes: ProtectionScopes,
        trustAnchors: TrustAnchorPort,
        decisions: DecisionPort,
        targets: TargetPort,
        evidence: EvidencePort,
        time: TimePort,
    ): AccessPort = AccessService(scopes, Authentication { null }, decisions, targets, evidence, time)
}
