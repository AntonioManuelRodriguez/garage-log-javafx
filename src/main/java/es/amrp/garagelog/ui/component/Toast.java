/**
 * Garage Log - Notificación flotante.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.component;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Muestra un mensaje que aparece abajo a la derecha y desaparece solo
 * ("Coche guardado", "Exportado a CSV"...).
 */
public final class Toast {

    private Toast() {
    }

    /**
     * @param host  StackPane raíz de la ventana
     * @param text  mensaje
     * @param error true para mostrarlo en rojo
     */
    public static void show(StackPane host, String text, boolean error) {
        Label msg = new Label(text);
        msg.getStyleClass().add("toast-text");
        HBox box = new HBox(10, Icons.of(error ? Icons.WARNING : Icons.CHECK, 16, "icon-on-accent"), msg);
        box.getStyleClass().addAll("toast", error ? "toast-error" : "toast-ok");
        box.setAlignment(Pos.CENTER_LEFT);
        box.setMaxSize(HBox.USE_PREF_SIZE, HBox.USE_PREF_SIZE);
        StackPane.setAlignment(box, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(box, new Insets(0, 28, 28, 0));
        host.getChildren().add(box);

        // Entra deslizando, espera y se desvanece
        box.setOpacity(0);
        box.setTranslateY(20);
        FadeTransition in = new FadeTransition(Duration.millis(180), box);
        in.setToValue(1);
        TranslateTransition up = new TranslateTransition(Duration.millis(180), box);
        up.setToY(0);
        PauseTransition wait = new PauseTransition(Duration.seconds(2.4));
        FadeTransition out = new FadeTransition(Duration.millis(300), box);
        out.setToValue(0);
        in.play();
        up.play();
        SequentialTransition seq = new SequentialTransition(wait, out);
        seq.setOnFinished(e -> host.getChildren().remove(box));
        seq.play();
    }
}
