package io.github.pt9912.openpep.domain

/**
 * Der Aufruf in protokollneutraler Form; über ihn wird entschieden, und genau er wird weitergeleitet (LH-FA-07).
 *
 * Bei HTTP sind das Host, Methode, dekodierte Pfadsegmente, Query-Parameter und Header, bei gRPC Authority, Aufrufart,
 * Dienst und Methode sowie Metadaten. Ein leeres letztes Segment in [path] steht für ein abschließendes Trennzeichen.
 * Den Zugangsnachweis führt ein Driving Adapter getrennt als [Credential], nicht in [metadata].
 *
 * Zusage: unveränderlich. Der Konstruktor weist Segmente ab, die leer sind oder nur aus Punkten bestehen, mit
 * Leerraum beginnen oder enden oder eines dieser Zeichen enthalten: `/`, `\`, `%`, `;`, Steuer- und Formatzeichen
 * sowie Zeichen, deren Unicode-Normalisierung einen Punkt oder eines der vier enthält, und weitere Schrägstriche
 * (LH-FA-01). [toString] nennt weder Pfad noch Werte.
 * [entry] und [operation] enthalten keine Steuerzeichen.
 * Grenze: Ob das Ziel die übrigen Segmente gleich liest, weist die Zielanwendung nach.
 */
public class Call(
    public val entry: String,
    public val operation: String,
    path: List<String>,
    parameters: List<Attribute> = emptyList(),
    metadata: List<Attribute> = emptyList(),
) {
    public val path: List<String> = path.frozen()
    public val parameters: List<Attribute> = parameters.frozen()
    public val metadata: List<Attribute> = metadata.frozen()

    init {
        require(isPlainName(entry)) { "Der Eingang ist leer oder enthält Steuerzeichen" }
        require(isPlainName(operation)) { "Die Operation ist leer oder enthält Steuerzeichen" }
        require(isUnambiguous(this.path)) { "Ein Pfadsegment ist mehrdeutig" }
    }

    override fun equals(other: Any?): Boolean =
        other is Call && entry == other.entry && operation == other.operation && path == other.path &&
            parameters == other.parameters && metadata == other.metadata

    override fun hashCode(): Int = listOf(entry, operation, path, parameters, metadata).hashCode()

    override fun toString(): String =
        "Call(operation=$operation, path=${path.size}, parameters=${parameters.size}, metadata=${metadata.size})"
}
