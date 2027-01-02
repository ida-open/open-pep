package io.github.pt9912.openpep.core

import io.github.pt9912.openpep.domain.Credential
import io.github.pt9912.openpep.domain.SecurityContext
import java.time.Instant

/** Prüft den Zugangsnachweis nach der Uhr des Zugriffs; null heißt ungültig, eine Ausnahme heißt nicht prüfbar. */
internal fun interface Authentication {
    fun authenticate(credential: Credential, now: () -> Instant): SecurityContext?
}
