package io.github.pt9912.openpep.domain

/** Ungeprüfter Zugangsnachweis des Aufrufers. Zusage: [toString] nennt den Wert nicht (LH-QA-04). */
public class Credential(public val value: String) {
    init {
        require(value.isNotBlank()) { "Ein Zugangsnachweis darf nicht leer sein" }
    }

    override fun toString(): String = "Credential(***)"
}
