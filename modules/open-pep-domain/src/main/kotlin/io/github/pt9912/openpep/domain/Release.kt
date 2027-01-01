package io.github.pt9912.openpep.domain

/**
 * Freigabe für genau einen Zugriff. Zusage: Sie entsteht allein in [DecisionRequest.authorize]. Ziel und Aufruf sind
 * die, über die entschieden wurde.
 * Grenze: Der Konstruktor ist für Kotlin-Code anderer Module gesperrt, für Java-Code nicht; Adaptercode ist
 * vertrauenswürdig (LH-RB-06).
 */
public class Release internal constructor(request: DecisionRequest, public val validity: Validity) {
    public val accessId: AccessId = request.accessId
    public val context: SecurityContext = request.context
    public val action: Action = request.action
    public val target: TargetId = request.target
    public val call: Call = request.call
}
