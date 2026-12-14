/**
 * Garage Log - Tipos de mantenimiento.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.model;

/**
 * Tipos de mantenimiento con su intervalo recomendado por defecto.
 * Los intervalos se usan para proponer la próxima fecha y los próximos km.
 */
public enum MaintenanceType {
    OIL("Cambio de aceite y filtro", 12, 15_000),
    ITV("ITV", 12, 0),
    TYRES("Neumáticos", 36, 40_000),
    BRAKES("Frenos (pastillas/discos)", 24, 30_000),
    TIMING("Distribución", 72, 120_000),
    FILTERS("Filtros (aire/combustible/habitáculo)", 24, 30_000),
    BATTERY("Batería", 48, 0),
    OTHER("Otro", 12, 0);

    private final String label;
    private final int monthsInterval;
    private final int kmInterval;

    MaintenanceType(String label, int monthsInterval, int kmInterval) {
        this.label = label;
        this.monthsInterval = monthsInterval;
        this.kmInterval = kmInterval;
    }

    /** Nombre en español para la interfaz. */
    public String label() {
        return label;
    }

    /** Cada cuántos meses se recomienda (0 si no aplica). */
    public int monthsInterval() {
        return monthsInterval;
    }

    /** Cada cuántos km se recomienda (0 si no aplica). */
    public int kmInterval() {
        return kmInterval;
    }

    @Override
    public String toString() {
        return label;
    }
}
