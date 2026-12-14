/**
 * Garage Log - Hoja de estilos de la app.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui;

import javafx.scene.control.DialogPane;

import java.util.Objects;

/**
 * Da acceso al CSS del tema oscuro "neón" para aplicarlo a la ventana y a los diálogos.
 */
public final class Theme {

    /** URL del fichero CSS dentro del jar. */
    public static final String CSS = Objects.requireNonNull(
            Theme.class.getResource("/es/amrp/garagelog/css/garage.css")).toExternalForm();

    private Theme() {
    }

    /** Aplica el tema a un diálogo (los diálogos son ventanas aparte y no heredan el CSS). */
    public static void apply(DialogPane pane) {
        pane.getStylesheets().add(CSS);
        pane.getStyleClass().add("garage-dialog");
    }
}
