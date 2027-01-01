package io.github.pt9912.openpep.domain

/**
 * Identität eines Aufrufers. Zusage: Aussteller und Kennung bestimmen sie gemeinsam; dieselbe Kennung bei zwei
 * Ausstellern ergibt zwei Principals (LH-FA-03). [toString] nennt die Kennung nicht (LH-QA-04).
 */
public data class Principal(public val issuer: Issuer, public val id: String) {
    init {
        require(id.isNotBlank()) { "Die Kennung eines Principals darf nicht leer sein" }
    }

    override fun toString(): String = "Principal(issuer=${issuer.value})"
}
