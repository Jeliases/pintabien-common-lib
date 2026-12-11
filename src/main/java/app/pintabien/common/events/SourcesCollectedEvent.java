package app.pintabien.common.events;

import app.pintabien.common.messaging.PintabienAmqp;
import app.pintabien.common.model.DocumentType;
import app.pintabien.common.model.Purpose;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;
import java.util.UUID;

/**
 * integrations-service -> scoring-service. Resultado por fuente con datos normalizados.
 * El documento viaja enmascarado: el scoring no necesita el DNI en claro.
 * {@code employment} (v1.3): empleo formal e ingresos en planilla; null en productores anteriores.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SourcesCollectedEvent(
        String eventId,
        String correlationId,
        UUID tenantId,
        UUID candidateId,
        Instant occurredAt,
        DocumentType documentType,
        String documentNumberMasked,
        Purpose purpose,
        EvaluationContext context,
        ProviderResult<ReniecData> reniec,
        ProviderResult<SbsData> sbs,
        ProviderResult<InfocorpData> infocorp,
        ProviderResult<AssetsData> assets,
        ProviderResult<EmploymentData> employment
) implements DomainEvent {

    /** Constructor del contrato v1.2 (sin empleo). */
    public SourcesCollectedEvent(String eventId, String correlationId, UUID tenantId, UUID candidateId, Instant occurredAt,
                                 DocumentType documentType, String documentNumberMasked, Purpose purpose, EvaluationContext context,
                                 ProviderResult<ReniecData> reniec, ProviderResult<SbsData> sbs,
                                 ProviderResult<InfocorpData> infocorp, ProviderResult<AssetsData> assets) {
        this(eventId, correlationId, tenantId, candidateId, occurredAt, documentType, documentNumberMasked, purpose, context,
                reniec, sbs, infocorp, assets, null);
    }

    /** Fabrica del contrato v1.2 (sin empleo). */
    public static SourcesCollectedEvent create(String correlationId, UUID tenantId, UUID candidateId,
                                               DocumentType documentType, String documentNumberMasked, Purpose purpose,
                                               EvaluationContext context,
                                               ProviderResult<ReniecData> reniec, ProviderResult<SbsData> sbs,
                                               ProviderResult<InfocorpData> infocorp, ProviderResult<AssetsData> assets) {
        return create(correlationId, tenantId, candidateId, documentType, documentNumberMasked, purpose, context, reniec, sbs,
                infocorp, assets, null);
    }

    public static SourcesCollectedEvent create(String correlationId, UUID tenantId, UUID candidateId,
                                               DocumentType documentType, String documentNumberMasked, Purpose purpose,
                                               EvaluationContext context,
                                               ProviderResult<ReniecData> reniec, ProviderResult<SbsData> sbs,
                                               ProviderResult<InfocorpData> infocorp, ProviderResult<AssetsData> assets,
                                               ProviderResult<EmploymentData> employment) {
        return new SourcesCollectedEvent(UUID.randomUUID().toString(), correlationId, tenantId, candidateId, Instant.now(),
                documentType, documentNumberMasked, purpose, context == null ? EvaluationContext.defaults() : context,
                reniec, sbs, infocorp, assets, employment);
    }

    @Override
    public String eventType() {
        return PintabienAmqp.RK_SOURCES_COLLECTED;
    }
}
