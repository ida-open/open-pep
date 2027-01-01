package io.github.pt9912.openpep.domain

/**
 * Name und Wert, die ein Aufruf oder eine Antwort mitführt. Ein Name ohne Wert trägt null und unterscheidet sich vom
 * leeren Wert. Zusage: [name] enthält keine Steuerzeichen, und [toString] nennt den Wert nicht (LH-QA-04).
 * Grenze: [value] darf Zeilenumbrüche enthalten; ein Adapter kodiert ihn nach den Regeln seines Protokolls oder weist
 * ihn ab.
 */
public data class Attribute(public val name: String, public val value: String?) {
    init {
        require(isPlainName(name)) { "Der Name eines Attributs ist leer oder enthält Steuerzeichen" }
    }

    override fun toString(): String = "Attribute(name=$name)"
}
