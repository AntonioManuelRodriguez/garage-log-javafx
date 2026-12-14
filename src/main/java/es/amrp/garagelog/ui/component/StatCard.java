/**
 * Garage Log - Tarjeta de indicador (KPI).
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.component;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Tarjeta con un icono, un título pequeño, un valor grande y un subtítulo.
 */
public class StatCard extends VBox {

    private final Label value = new Label();
    private final Label caption = new Label();

    /**
     * @param title  título (por ejemplo "Inversión total")
     * @param icon   icono SVG de {@link Icons}
     * @param accent variante de color: "pink", "purple", "cyan" o "amber"
     */
    public StatCard(String title, String icon, String accent) {
        getStyleClass().addAll("stat-card", "accent-" + accent);

        Label t = new Label(title.toUpperCase());
        t.getStyleClass().add("stat-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        StackPaneIcon badge = new StackPaneIcon(icon);
        HBox top = new HBox(t, spacer, badge);
        top.setAlignment(Pos.CENTER_LEFT);

        value.getStyleClass().add("stat-value");
        caption.getStyleClass().add("stat-caption");

        getChildren().addAll(top, value, caption);
        setSpacing(6);
        HBox.setHgrow(this, Priority.ALWAYS);
        setMaxWidth(Double.MAX_VALUE);
    }

    /** Cambia el valor y el subtítulo. */
    public void set(String v, String c) {
        value.setText(v);
        caption.setText(c);
    }

    /** Círculo de color con el icono dentro. */
    private static final class StackPaneIcon extends javafx.scene.layout.StackPane {
        StackPaneIcon(String icon) {
            getStyleClass().add("stat-icon");
            getChildren().add(Icons.of(icon, 18, "icon-on-accent"));
            setMinSize(36, 36);
            setMaxSize(36, 36);
        }
    }
}
