package io.github.pt9912.openpep.domain

/** Ergebnis der Authentisierung. Abgrenzung: Es gewährt noch keinen Zugriff (LH-FA-02). */
public data class SecurityContext(
    public val principal: Principal,
    public val tenant: TenantId?,
    public val validity: Validity,
)
