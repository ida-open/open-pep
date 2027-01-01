package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.domain.Credential
import io.github.pt9912.openpep.domain.SecurityContext

/** Prüft den Zugangsnachweis; null heißt ungültig, eine Ausnahme heißt nicht prüfbar. */
internal fun interface Authentication {
    fun authenticate(credential: Credential): SecurityContext?
}
