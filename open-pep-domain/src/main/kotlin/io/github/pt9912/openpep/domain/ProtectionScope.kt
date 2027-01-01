package io.github.pt9912.openpep.domain

/** Schutzbereich: die Routen, die unter einem Schutzvertrag stehen (LH-FA-01). */
public class ProtectionScope(public val id: ScopeId, routes: List<Route>) {
    public val routes: List<Route> = routes.frozen()

    init {
        require(this.routes.isNotEmpty()) { "Ein Schutzbereich braucht mindestens eine Route" }
    }
}
