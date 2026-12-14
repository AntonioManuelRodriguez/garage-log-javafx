/**
 * Garage Log - Etiqueta de color.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.component;

import javafx.scene.control.Label;

/**
 * Pequeña etiqueta redondeada (chip) para estados, categorías y avisos.
 */
public class Badge extends Label {

    /** Badge con una clase CSS predefinida (status-installed, alert-overdue...). */
    public Badge(String text, String styleClass) {
        super(text);
        getStyleClass().addAll("badge", styleClass);
        // Que nunca se encoja ni se corte con "..."
        setMinWidth(USE_PREF_SIZE);
    }

    /** Badge con un color concreto (para las categorías de mods). */
    public static Badge colored(String text, String hex) {
        Badge b = new Badge(text, "badge-custom");
        b.setStyle("-fx-text-fill: " + hex + "; -fx-border-color: " + hex + "66; -fx-background-color: " + hex + "1f;");
        return b;
    }
}
