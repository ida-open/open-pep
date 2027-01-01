package io.github.pt9912.openpep.adapterapi

import io.github.pt9912.openpep.domain.Release

/**
 * Ziel (ARC-016). Ein Adapter leitet genau den Aufruf aus [Release] an genau dessen Ziel, folgt keiner Umleitung und
 * wiederholt nicht selbst (LH-FA-07). Grenze: Bis zum ersten Release ist der Port nicht stabil.
 */
public interface TargetPort {
    /**
     * Beginnt die Weiterleitung. Das Hexagon ruft [forward] und danach [RunningAccess.awaitEnd] im Thread des
     * Aufrufers auf. Eine Ausnahme vor [ReleasedExchange.complete] gilt als unklarer Ausgang.
     * Grenze: Beenden lässt sich ein Zugriff erst, wenn [forward] zurückgekehrt ist; bis dahin sperrt das Ende der
     * Freigabe allein den [ReleasedExchange]. Ein Adapter überträgt deshalb in [RunningAccess.awaitEnd].
     */
    public fun forward(release: Release, exchange: ReleasedExchange): RunningAccess
}

/** Ein weitergeleiteter Zugriff, auch ein lang laufender Strom. */
public interface RunningAccess {
    /** Blockiert bis zum Ende. Als vollständig gilt der Zugriff allein durch [ReleasedExchange.complete]. */
    public fun awaitEnd()

    /**
     * Fordert die Beendigung an und wartet nicht auf ihre Wirkung; [awaitEnd] kehrt danach zurück. Der Aufruf kommt
     * höchstens einmal, auch aus einem anderen Thread und auch wenn der Zugriff schon beendet ist.
     */
    public fun terminate()
}
