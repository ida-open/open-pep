package io.github.pt9912.openpep.adapterapi

import io.github.pt9912.openpep.domain.Attribute

/**
 * Datenweg des Ziels zum Aufrufer, vom Hexagon überwacht. Zusage: Nach dem Ende der Freigabe oder des Zugriffs wirft
 * jeder Aufruf [ExchangeClosedException]; einen Abbruch durch den Aufrufer meldet eine Ausnahme. Beide Richtungen
 * dürfen gleichzeitig aus verschiedenen Threads genutzt werden.
 */
public interface ReleasedExchange {
    /**
     * Nächster Abschnitt der Anfrage; blockiert, bis einer vorliegt. Null heißt: Die Anfrage ist vollständig. Nach
     * einer Ausnahme bricht der Adapter die Übertragung zum Ziel ab und schließt sie nicht ordentlich. Antwortet das
     * Ziel vor dem Ende der Anfrage, lässt er einen wartenden Aufruf stehen. Das Hexagon löst ihn, sobald
     * [RunningAccess.awaitEnd] zurückkehrt; dieses wartet deshalb nicht auf ihn.
     */
    public fun receive(): ByteArray?

    /** Beginnt die Antwort mit dem Status in der Schreibweise des Ziels; einmal je Zugriff. */
    public fun respond(status: String, metadata: List<Attribute>)

    /** Übergibt einen Abschnitt der begonnenen Antwort; blockiert, bis der Aufrufer ihn abnimmt. */
    public fun send(chunk: ByteArray)

    /**
     * Schließt die begonnene Antwort ab; erst damit gilt der Zugriff als vollständig. Nach einer gescheiterten
     * Übergabe wirft der Aufruf [IllegalStateException].
     */
    public fun complete(trailers: List<Attribute>)
}

/** Freigabe oder Zugriff ist beendet; der Adapter bricht die Übertragung zum Ziel ab. */
public class ExchangeClosedException : IllegalStateException("Freigabe oder Zugriff ist beendet")
