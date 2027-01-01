package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.adapterapi.DecisionPort
import io.github.pt9912.openpep.adapterapi.EvidencePort
import io.github.pt9912.openpep.adapterapi.TargetPort
import io.github.pt9912.openpep.adapterapi.TimePort
import io.github.pt9912.openpep.api.AccessPort
import io.github.pt9912.openpep.api.AccessRequest
import io.github.pt9912.openpep.api.AccessResult
import io.github.pt9912.openpep.api.Exchange
import io.github.pt9912.openpep.domain.ProtectionScopes
import java.time.Duration

/**
 * Führt jeden Zugriff durch alle Pflichtprüfungen; die Reihenfolge steht in [AccessRun]. [tick] ist die längste Zeit
 * zwischen zwei Blicken auf die Uhr; um so viel später wirkt eine vorgestellte Uhr auf einen ruhenden Strom.
 * [startThread] startet Wächter und Helfer als Plattform-Threads, damit blockierte virtuelle Threads sie nicht
 * aufhalten.
 */
internal class AccessService(
    val scopes: ProtectionScopes,
    val authentication: Authentication,
    val decisions: DecisionPort,
    val targets: TargetPort,
    val evidence: EvidencePort,
    val time: TimePort,
    val tick: Duration = Duration.ofSeconds(1),
    val startThread: (() -> Unit) -> Thread = { Thread.ofPlatform().daemon().name("open-pep-access").start(it) },
) : AccessPort {
    override fun access(request: AccessRequest, exchange: Exchange): AccessResult =
        AccessRun(this, request, exchange).run()
}
