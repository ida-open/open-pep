package io.github.pt9912.openpep.adapterapi

import io.github.pt9912.openpep.domain.Decision
import io.github.pt9912.openpep.domain.DecisionRequest

/**
 * Entscheidungsinstanz (ARC-014). Eine Ausnahme verweigert den Zugriff; eine andere Instanz wird nicht gefragt.
 * Grenze: Das Hexagon begrenzt die Dauer von [decide] nicht; die Frist aus LH-QA-03 hält es damit nicht ein.
 * Bis zum ersten Release ist der Port nicht stabil.
 */
public interface DecisionPort {
    public fun decide(request: DecisionRequest): Decision
}
