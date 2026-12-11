package app.pintabien.common.model;

/** Proveedores externos consultados por integrations-service. */
public enum Provider {
    RENIEC,
    SBS,
    INFOCORP,
    ASSETS,
    /** Empleo formal e ingresos en planilla (v1.3). No critica: sin ella la evaluacion sigue completa. */
    EMPLOYMENT;

    /** SBS e Infocorp son fuentes criticas: sin ellas la evaluacion queda INCOMPLETA. */
    public boolean critical() {
        return this == SBS || this == INFOCORP;
    }
}
