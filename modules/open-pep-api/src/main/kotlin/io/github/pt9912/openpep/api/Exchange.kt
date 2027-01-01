package io.github.pt9912.openpep.api

import io.github.pt9912.openpep.domain.Attribute

/**
 * Datenweg zum Aufrufer, vom Driving Adapter umgesetzt. Beide Richtungen sind Byteströme, deren Abschnitte keine
 * Bedeutung tragen; sie dürfen gleichzeitig aus verschiedenen Threads genutzt werden. Bricht der Aufrufer ab, wirft
 * jeder Aufruf außer [close] eine Ausnahme.
 */
public interface Exchange {
    /**
     * Nächster Abschnitt der Anfrage; blockiert, bis einer vorliegt. Null heißt: Die Anfrage ist vollständig gelesen;
     * eine abgebrochene oder gekürzte Anfrage ist eine Ausnahme.
     */
    public fun receive(): ByteArray?

    /** Beginnt die Antwort mit dem Status in der Schreibweise des Ziels. */
    public fun respond(status: String, metadata: List<Attribute>)

    /** Übergibt einen Abschnitt der Antwort; blockiert, bis der Aufrufer ihn abnimmt. */
    public fun send(chunk: ByteArray)

    /** Schließt die Antwort vollständig ab. */
    public fun complete(trailers: List<Attribute>)

    /**
     * Ende des Zugriffs: löst wartende Aufrufe mit einer Ausnahme und bricht eine Antwort ab, die nicht mit [complete]
     * abgeschlossen ist. Jeder spätere Aufruf wirft. [close] wartet nicht auf den Aufrufer. Das Hexagon ruft es nach
     * jeder Weiterleitung einmal auf, auch aus einem anderen Thread.
     */
    public fun close()
}
