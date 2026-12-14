/**
 * Garage Log - Base común de las pantallas.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.view;

import es.amrp.garagelog.ui.AppContext;
import es.amrp.garagelog.ui.component.Icons;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Cada pantalla tiene una cabecera (título, subtítulo y botones) y un contenido con scroll.
 */
public abstract class BaseView {

    protected final AppContext ctx;
    protected final VBox content = new VBox(22);
    private final ScrollPane scroll = new ScrollPane(content);

    protected BaseView(AppContext ctx) {
        this.ctx = ctx;
        content.getStyleClass().add("page");
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    }

    /** Nodo raíz de la pantalla. */
    public Node root() {
        return scroll;
    }

    /** Vuelve a leer los datos y repinta. */
    public abstract void refresh();

    /** Cabecera estándar con título, subtítulo y acciones a la derecha. */
    protected HBox header(String title, String subtitle, Node... actions) {
        Label t = new Label(title);
        t.getStyleClass().add("page-title");
        Label s = new Label(subtitle);
        s.getStyleClass().add("page-subtitle");
        VBox texts = new VBox(2, t, s);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox h = new HBox(10, texts, spacer);
        h.getChildren().addAll(actions);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    /** Tarjeta contenedora con título. */
    protected static VBox card(String title, Node body) {
        Label t = new Label(title);
        t.getStyleClass().add("card-title");
        VBox box = new VBox(14, t, body);
        box.getStyleClass().add("card");
        return box;
    }

    /** Botón principal (rosa) con icono. */
    protected static Button primary(String text, String icon) {
        Button b = new Button(text, Icons.of(icon, 16, "icon-on-accent"));
        b.getStyleClass().add("btn-primary");
        return b;
    }

    /** Botón secundario con icono. */
    protected static Button secondary(String text, String icon) {
        Button b = new Button(text, Icons.of(icon, 16));
        b.getStyleClass().add("btn-secondary");
        return b;
    }

    /** Botón solo icono (editar, borrar...). */
    protected static Button iconButton(String icon, String tooltip, String extraClass) {
        Button b = new Button(null, Icons.of(icon, 16));
        b.getStyleClass().addAll("btn-icon", extraClass);
        b.setTooltip(new javafx.scene.control.Tooltip(tooltip));
        return b;
    }

    /** Texto gris de "no hay nada aquí". */
    protected static Label empty(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("empty");
        return l;
    }

    /**
     * Reparte el ancho de la tabla entre columnas según unos pesos
     * (con CONSTRAINED_RESIZE_POLICY las columnas salen todas iguales si no).
     */
    protected static void columnWeights(javafx.scene.control.TableView<?> table, double... weights) {
        double total = 0;
        for (double w : weights) {
            total += w;
        }
        for (int i = 0; i < weights.length && i < table.getColumns().size(); i++) {
            javafx.scene.control.TableColumn<?, ?> c = table.getColumns().get(i);
            double pct = weights[i] / total;
            c.setMaxWidth(1_000_000 * pct);
            c.setPrefWidth(1_000 * pct);
            c.setMinWidth(40);
        }
    }

    /** Ejecuta una acción y si falla muestra el error en una notificación. */
    protected void safely(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            ctx.toast(e.getMessage() == null ? "Ha ocurrido un error" : e.getMessage(), true);
        }
    }
}
