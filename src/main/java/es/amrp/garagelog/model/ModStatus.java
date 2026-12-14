/**
 * Garage Log - Estados de una modificación.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.model;

/**
 * En qué punto está una modificación: idea, comprada o ya montada.
 */
public enum ModStatus {
    WISHLIST("Wishlist", "status-wishlist"),
    PURCHASED("Comprada", "status-purchased"),
    INSTALLED("Instalada", "status-installed");

    private final String label;
    private final String styleClass;

    ModStatus(String label, String styleClass) {
        this.label = label;
        this.styleClass = styleClass;
    }

    /** Nombre en español para la interfaz. */
    public String label() {
        return label;
    }

    /** Clase CSS de la etiqueta de color que la representa. */
    public String styleClass() {
        return styleClass;
    }

    @Override
    public String toString() {
        return label;
    }
}
