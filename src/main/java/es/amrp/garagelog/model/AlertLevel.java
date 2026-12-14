/**
 * Garage Log - Nivel de aviso de un mantenimiento.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.model;

/**
 * Cómo de urgente es la próxima revisión.
 */
public enum AlertLevel {
    OVERDUE("Vencido", "alert-overdue"),
    SOON("Pronto", "alert-soon"),
    OK("Al día", "alert-ok");

    private final String label;
    private final String styleClass;

    AlertLevel(String label, String styleClass) {
        this.label = label;
        this.styleClass = styleClass;
    }

    /** Texto para la etiqueta. */
    public String label() {
        return label;
    }

    /** Clase CSS de la etiqueta. */
    public String styleClass() {
        return styleClass;
    }
}
