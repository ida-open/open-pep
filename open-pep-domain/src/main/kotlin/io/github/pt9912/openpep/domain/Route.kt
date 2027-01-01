package io.github.pt9912.openpep.domain

/**
 * Ordnet Aufrufe einer Ressource, einer Aktion und einem Ziel zu. Mit [subtree] gilt sie auch für alle Pfade unterhalb
 * von [path], sonst nur für genau diesen, auch beim abschließenden
 * Trennzeichen. Eingang, Operation und Segmente vergleicht sie buchstabengetreu.
 */
public class Route(
    public val entry: String,
    public val operation: String,
    path: List<String>,
    public val subtree: Boolean,
    public val resource: Resource,
    public val action: Action,
    public val target: TargetId,
) {
    public val path: List<String> = path.frozen()

    init {
        require(isPlainName(entry)) { "Der Eingang ist leer oder enthält Steuerzeichen" }
        require(isPlainName(operation)) { "Die Operation ist leer oder enthält Steuerzeichen" }
        require(isUnambiguous(this.path)) { "Ein Pfadsegment ist mehrdeutig" }
        require(!subtree || this.path.lastOrNull() != "") { "Ein Teilbaum endet nicht mit einem Trennzeichen" }
    }

    public fun matches(call: Call): Boolean =
        entry == call.entry && operation == call.operation &&
            if (subtree) call.path.take(path.size) == path else call.path == path
}
