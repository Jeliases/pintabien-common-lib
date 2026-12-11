package app.pintabien.common.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;

/**
 * Empleo formal e ingresos reportados en planilla (v1.3). Fuente: base de planillas por periodo (proveedor configurable).
 *
 * <p>El sueldo llega como RANGO (p. ej. "S/ 2,500 - 3,500"), no como monto exacto: {@code monthlyIncomeMin} es el limite
 * inferior (lo que se usa para la capacidad de pago, criterio conservador) y {@code monthlyIncomeMax} el superior (null si
 * el rango es abierto, p. ej. "mas de S/ 10,000").
 *
 * @param lastPeriod                ultimo periodo con planilla (yyyy-MM)
 * @param jobs                      empleos del ultimo periodo (puede haber mas de uno)
 * @param monthlyIncomeMin          suma de los limites inferiores de los empleos del ultimo periodo
 * @param monthlyIncomeMax          suma de los limites superiores (null si algun rango es abierto)
 * @param salaryRange               rango del empleo principal (el de mayor sueldo), tal cual lo reporta la fuente
 * @param incomeLevel               nivel de ingreso del empleo principal (BAJO, MEDIO, ALTO... o A-E)
 * @param monthsWithCurrentEmployer periodos consecutivos con el empleador principal hasta el ultimo periodo
 * @param monthsReported            periodos con planilla en el historial disponible
 * @param employersCount            empleadores distintos en el historial disponible
 * @param historyFrom               primer periodo del historial disponible (yyyy-MM); la fuente trae el ano en curso
 * @param history                   un registro por periodo, del mas antiguo al mas reciente
 * @param monthlySalary             (v1.4) sueldo mensual tipico: por cada empleo del ultimo periodo, la mediana de sus sueldos
 *                                  exactos en los ultimos 6 periodos (asi una gratificacion o un bono no lo inflan), sumada;
 *                                  null si la fuente no trae el monto de alguno (entonces solo hay rango)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EmploymentData(
        String lastPeriod,
        List<Job> jobs,
        BigDecimal monthlyIncomeMin,
        BigDecimal monthlyIncomeMax,
        String salaryRange,
        String incomeLevel,
        int monthsWithCurrentEmployer,
        int monthsReported,
        int employersCount,
        String historyFrom,
        List<Period> history,
        BigDecimal monthlySalary
) {
    /** Firma v1.3 (sin sueldo exacto). */
    public EmploymentData(String lastPeriod, List<Job> jobs, BigDecimal monthlyIncomeMin, BigDecimal monthlyIncomeMax,
                          String salaryRange, String incomeLevel, int monthsWithCurrentEmployer, int monthsReported,
                          int employersCount, String historyFrom, List<Period> history) {
        this(lastPeriod, jobs, monthlyIncomeMin, monthlyIncomeMax, salaryRange, incomeLevel, monthsWithCurrentEmployer,
                monthsReported, employersCount, historyFrom, history, null);
    }

    /** true si tiene al menos un empleo en el ultimo periodo reportado. */
    public boolean employed() {
        return jobs != null && !jobs.isEmpty();
    }

    /**
     * Un empleo (empleador) en un periodo.
     *
     * @param employerRuc  RUC del empleador
     * @param employerName razon social del empleador
     * @param salaryRange  rango de sueldo tal cual lo reporta la fuente
     * @param incomeLevel  nivel de ingreso tal cual lo reporta la fuente
     * @param incomeMin    limite inferior del rango (null si no se pudo leer)
     * @param incomeMax    limite superior del rango (null si es abierto o no se pudo leer)
     * @param salary       (v1.4) sueldo mensual exacto reportado en planilla; null si la fuente solo da el rango
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Job(String employerRuc, String employerName, String salaryRange, String incomeLevel, BigDecimal incomeMin,
                      BigDecimal incomeMax, BigDecimal salary) {
        /** Firma v1.3 (sin sueldo exacto). */
        public Job(String employerRuc, String employerName, String salaryRange, String incomeLevel, BigDecimal incomeMin,
                   BigDecimal incomeMax) {
            this(employerRuc, employerName, salaryRange, incomeLevel, incomeMin, incomeMax, null);
        }
    }

    /**
     * Resumen de un periodo.
     *
     * @param period    yyyy-MM
     * @param employers empleadores que lo reportan en el periodo
     * @param incomeMin suma de limites inferiores del periodo
     * @param mainEmployerRuc RUC del empleador de mayor sueldo del periodo
     * @param salary    (v1.5) suma de los sueldos exactos del periodo; null si ningun empleo del periodo trae el monto
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Period(String period, int employers, BigDecimal incomeMin, String mainEmployerRuc, BigDecimal salary) {
        /** Firma v1.4 (sin sueldo del periodo). */
        public Period(String period, int employers, BigDecimal incomeMin, String mainEmployerRuc) {
            this(period, employers, incomeMin, mainEmployerRuc, null);
        }
    }
}
