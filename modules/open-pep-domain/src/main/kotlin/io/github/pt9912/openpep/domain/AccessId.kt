package io.github.pt9912.openpep.domain

/** Kennung eines Zugriffs. Zusage: nie leer. Die Eindeutigkeit über Replikate verantwortet, wer sie vergibt. */
public data class AccessId(public val value: String) {
    init {
        require(value.isNotBlank()) { "AccessId darf nicht leer sein" }
    }
}
