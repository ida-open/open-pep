package io.github.pt9912.openpep.domain

/** Ergebnis von [DecisionRequest.authorize]. */
public sealed interface Authorization {
    public class Granted internal constructor(public val release: Release) : Authorization

    public class Refused internal constructor(public val reason: DenialReason) : Authorization
}
