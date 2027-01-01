package io.github.pt9912.openpep.domain

/** Alle Schutzbereiche einer Komposition. Zusage: Jede Kennung kommt einmal vor. */
public class ProtectionScopes(scopes: List<ProtectionScope>) {
    private val scopes: List<ProtectionScope> = scopes.frozen()

    init {
        require(this.scopes.map { it.id }.toSet().size == this.scopes.size) { "Doppelte Kennung eines Schutzbereichs" }
    }

    /** Die eine Route, die [call] erfasst; null, wenn es keine oder mehr als eine gibt, auch über Bereiche hinweg. */
    public fun assign(call: Call): Assignment? =
        scopes.flatMap { scope -> scope.routes.filter { it.matches(call) }.map { Assignment(scope.id, it) } }
            .singleOrNull()

    public class Assignment internal constructor(public val scope: ScopeId, public val route: Route)
}
