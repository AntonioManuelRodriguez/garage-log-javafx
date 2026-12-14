/**
 * Garage Log - Categorías de modificaciones.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.model;

/**
 * Tipo de modificación que se le puede hacer a un coche.
 * Cada categoría tiene un nombre visible y un color para las gráficas y etiquetas.
 */
public enum ModCategory {
    ENGINE("Motor", "#ff2e88"),
    EXHAUST("Escape", "#ff7a2e"),
    AUDIO("Audio", "#8b5cf6"),
    WHEELS("Llantas y ruedas", "#22d3ee"),
    SUSPENSION("Suspensión", "#10b981"),
    EXTERIOR("Exterior", "#facc15"),
    INTERIOR("Interior", "#60a5fa"),
    LIGHTING("Iluminación", "#f472b6"),
    OTHER("Otros", "#94a3b8");

    private final String label;
    private final String color;

    ModCategory(String label, String color) {
        this.label = label;
        this.color = color;
    }

    /** Nombre en español para la interfaz. */
    public String label() {
        return label;
    }

    /** Color asociado (hexadecimal). */
    public String color() {
        return color;
    }

    @Override
    public String toString() {
        return label;
    }
}
