package io.github.pt9912.openpep.api

import io.github.pt9912.openpep.domain.Call
import io.github.pt9912.openpep.domain.Credential

/**
 * Eingang für jeden Zugriff (ARC-009), gleich für jedes Protokoll.
 *
 * Zusage: [access] blockiert bis zum Ende des Zugriffs, prüft jede Anfrage neu und meldet jeden Ausgang als
 * [AccessResult], auch Fehler. Jede Anfrage auf derselben Verbindung ist ein eigener Aufruf von [access] (LH-FA-07).
 * Grenze: Der Port fragt nicht ab, welche protokollgebundenen Prüfungen der Adapter beherrscht (LH-RB-06). Bis zum
 * ersten Release ist er nicht stabil.
 */
public interface AccessPort {
    public fun access(request: AccessRequest, exchange: Exchange): AccessResult
}

/** Aufruf und Zugangsnachweis; ohne [credential] wird verweigert. */
public class AccessRequest(public val call: Call, public val credential: Credential?)
