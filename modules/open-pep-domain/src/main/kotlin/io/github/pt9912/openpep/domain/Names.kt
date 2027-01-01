package io.github.pt9912.openpep.domain

import java.util.Collections

/** Aussteller eines Tokens. */
public data class Issuer(public val value: String) {
    init {
        require(value.isNotBlank()) { "Issuer darf nicht leer sein" }
    }
}

/** Mandant, zu dem ein Principal gehört. */
public data class TenantId(public val value: String) {
    init {
        require(value.isNotBlank()) { "TenantId darf nicht leer sein" }
    }
}

/** Kennung eines Schutzbereichs. */
public data class ScopeId(public val value: String) {
    init {
        require(value.isNotBlank()) { "ScopeId darf nicht leer sein" }
    }
}

/** Geschützte Ressource, über die entschieden wird. */
public data class Resource(public val value: String) {
    init {
        require(value.isNotBlank()) { "Resource darf nicht leer sein" }
    }
}

/** Aktion auf einer Ressource. */
public data class Action(public val value: String) {
    init {
        require(value.isNotBlank()) { "Action darf nicht leer sein" }
    }
}

/** Freigegebenes Ziel. Die Route legt es fest, nie der Aufrufer (LH-FA-22). */
public data class TargetId(public val value: String) {
    init {
        require(value.isNotBlank()) { "TargetId darf nicht leer sein" }
    }
}

/** Kopie, die nach der Prüfung niemand mehr ändert. */
internal fun <T> List<T>.frozen(): List<T> = Collections.unmodifiableList(ArrayList(this))
