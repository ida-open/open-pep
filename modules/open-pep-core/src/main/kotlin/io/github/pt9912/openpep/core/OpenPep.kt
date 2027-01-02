package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.adapterapi.DecisionPort
import io.github.pt9912.openpep.adapterapi.EvidencePort
import io.github.pt9912.openpep.adapterapi.TargetPort
import io.github.pt9912.openpep.adapterapi.TimePort
import io.github.pt9912.openpep.adapterapi.TrustAnchorPort
import io.github.pt9912.openpep.api.AccessPort
import io.github.pt9912.openpep.domain.ProtectionScopes
import io.github.pt9912.openpep.domain.TrustedIssuers

/** Verbindet das Hexagon mit den Driven Adaptern einer Komposition. */
public object OpenPep {
    /**
     * Zusage: Jeder Port ist Pflicht, und keine Prüfung ist abwählbar (LH-RB-06).
     * Zugelassen sind allein Access Tokens der [issuers]; eine Entscheidung trifft erst der Port [decisions].
     */
    public fun accessPort(
        scopes: ProtectionScopes,
        issuers: TrustedIssuers,
        trustAnchors: TrustAnchorPort,
        decisions: DecisionPort,
        targets: TargetPort,
        evidence: EvidencePort,
        time: TimePort,
    ): AccessPort = AccessService(
        scopes, TokenAuthentication(issuers, trustAnchors), decisions, targets, evidence, time,
    )
}
