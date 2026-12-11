# pintabien-common-lib

Contratos de eventos, enums compartidos y utilidades pequeñas de **Pintabien.app**.
Se publica como artefacto Maven (`app.pintabien:pintabien-common-lib`) con **SemVer**.

> Regla de oro: los cambios en eventos deben ser **retrocompatibles** (agregar campos, nunca quitarlos ni
> renombrarlos). Un cambio incompatible exige un **nuevo evento** (p. ej. `EvaluationCompletedV2Event`) y
> una versión MAJOR de la librería.

## Contenido

| Paquete | Qué hay |
|---|---|
| `app.pintabien.common.events` | `DomainEvent` y los 4 eventos: `EvaluationRequestedEvent`, `SourcesCollectedEvent`, `EvaluationCompletedEvent`, `DeclarationSubmittedEvent`; DTOs de proveedores (`ReniecData`, `SbsData`, `InfocorpData`, `AssetsData`, `EmploymentData`), `ProviderResult<T>`, `FiredRule`, `EvaluationContext`, `EventJson` |
| `app.pintabien.common.model` | Enums: `TrafficLight`, `EvaluationResultStatus`, `DocumentType`, `Purpose` (producto de crédito), `BusinessType` (giro), `Provider`, `SourceStatus`, `SbsRating`, `DeclarationStatus`, `CandidateEvaluationStatus`; códigos de `Warnings` |
| `app.pintabien.common.messaging` | `PintabienAmqp`: exchange `pintabien.events`, DLX, routing keys y convención de nombres de colas |
| `app.pintabien.common.util` | `DocumentMasker` (`44****45`), `DocumentHasher` (SHA-256 para claves de caché), `CorrelationIds`, `TenantContext`, `Headers` |

## Eventos (exchange `pintabien.events`, tipo *topic*)

Todos los eventos llevan `eventId`, `correlationId`, `tenantId`, `candidateId`, `occurredAt`.
Los consumidores **deben ser idempotentes** (descartar `eventId` repetidos).

| Routing key | Productor → Consumidor | Payload |
|---|---|---|
| `evaluation.requested` | core → integrations | documento en claro (solo dentro del broker), producto solicitado (`purpose`), `EvaluationContext` (tolerancias del tenant, estado de la declaración, monto, plazo y giro) |
| `sources.collected` | integrations → scoring | `ProviderResult` por fuente (RENIEC, SBS, INFOCORP, ASSETS y, desde 1.3, EMPLOYMENT) con `status` OK/ERROR/NO_DATA y datos normalizados; documento **enmascarado** |
| `evaluation.completed` | scoring → core | `evaluationId`, `color`, `score`, `status` COMPLETA/INCOMPLETA, versión de reglas, `firedRules`, `warnings` |
| `declaration.submitted` | core → scoring | declaración informativa enviada/validada; scoring re-evalúa con el último snapshot |

### Ejemplo `evaluation.completed`
```json
{
  "eventId": "6f1c…", "correlationId": "9a2b…", "tenantId": "…", "candidateId": "…",
  "occurredAt": "2026-11-01T15:04:05Z", "evaluationId": "…",
  "color": "AMARILLO", "score": 58, "status": "COMPLETA", "ruleSetVersion": "global-v1",
  "firedRules": [{"ruleId": "amarillo-sin-planilla", "name": "...", "color": "AMARILLO", "priority": 3, "message": "...", "matchedFacts": {"payrollDetected": false}}],
  "warnings": ["REQUIERE_DECLARACION"]
}
```

## Uso desde un servicio

```xml
<dependency>
  <groupId>app.pintabien</groupId>
  <artifactId>pintabien-common-lib</artifactId>
  <version>1.5.0</version>
</dependency>
```

- **Desarrollo local:** `./mvnw install` en este repo deja el artefacto en `~/.m2`.
- **CI / producción:** el artefacto se publica en GitHub Packages al crear un tag `vX.Y.Z`. Los consumidores
  declaran el repositorio `https://maven.pkg.github.com/Jeliases/pintabien-common-lib` y autentican con
  `GITHUB_ACTOR`/`GITHUB_TOKEN` (scope `read:packages`) en `~/.m2/settings.xml`.

## Build

```bash
./mvnw verify
```

## Versionado

- `1.0.0` — versión inicial: 4 eventos, DTOs de proveedores, utilidades.
- `1.1.0` — `SbsData` con detalle RCC (entidades, historial mensual, castigos, % Normal, peor calificación 12m); `ProviderResult.mode` (`real`/`mock`/`off`) y `notContracted()`; `EvaluationContext.declaredMonthlyIncome`. Todo aditivo: los constructores v1.0 se conservan.
- `1.2.0` — Pintabien evalúa crédito en general: `Purpose` suma productos (`PRESTAMO_PERSONAL`, `CONSUMO`, `VEHICULAR`, `HIPOTECARIO`, `TARJETA`, `NEGOCIO`, `OTRO`; `COMPRA` = hipotecario), enum `BusinessType` (giro del tenant) y `EvaluationContext.requestedAmount`, `termMonths`, `businessType`. `EventJson` lee enums desconocidos como su valor por defecto (`OTRO`): los consumidores deben activar `READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE`. Todo aditivo.
- `1.5.0` — `EmploymentData.Period.salary`: sueldo exacto de cada periodo del historial (para mostrar la evolucion del sueldo). `monthlySalary` pasa a ser el sueldo tipico (mediana de los ultimos 6 periodos). Aditivo: se conserva el constructor de 1.4.
- `1.4.0` — `EmploymentData.monthlySalary` y `EmploymentData.Job.salary`: sueldo mensual exacto de la planilla cuando la fuente lo trae (null si solo hay rango). Aditivo: se conservan los constructores de 1.3.
- `1.3.0` — Nueva fuente `Provider.EMPLOYMENT` con `EmploymentData` (empleo formal e ingresos en planilla: empleador, rango de sueldo, nivel de ingreso, meses con el empleador actual, historial por periodo) y `SourcesCollectedEvent.employment`; `SbsData.creditLineTotal` / `creditLineUsed` (líneas de crédito otorgadas y usadas) con `creditLineUsagePercent()`. Todo aditivo: se conservan los constructores y `create(...)` de 1.2. Los consumidores de `sources.collected` deben actualizarse antes que el productor (el enum `Provider` suma un valor).
- Cambios **MINOR**: agregar campos opcionales / nuevos enums (los consumidores ignoran lo desconocido).
- Cambios **MAJOR**: quitar/renombrar campos → en su lugar crear un evento nuevo.
