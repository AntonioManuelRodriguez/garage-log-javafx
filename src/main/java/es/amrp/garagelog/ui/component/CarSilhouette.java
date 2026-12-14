/**
 * Garage Log - Silueta de coche dibujada en vectorial.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.component;

import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;

/**
 * Dibuja una silueta lateral de coche deportivo pintada con el color del coche,
 * con brillo neón debajo y llantas. Hace de "foto" en las tarjetas del garaje.
 */
public class CarSilhouette extends StackPane {

    // Carrocería vista de lado (coordenadas en un lienzo de 240x80)
    private static final String BODY =
            "M8 58 C8 50 14 46 30 44 L62 40 C76 28 96 18 122 17 L150 17 C170 17 186 26 200 38 "
            + "L222 42 C232 44 236 49 236 56 L236 60 C236 63 234 64 231 64 L212 64 "
            + "C212 52 202 44 191 44 C180 44 170 52 170 64 L76 64 C76 52 66 44 55 44 "
            + "C44 44 34 52 34 64 L13 64 C10 64 8 62 8 58 Z";
    // Ventanillas
    private static final String WINDOWS =
            "M72 40 C84 30 100 23 120 22 L124 22 L124 40 Z M130 22 L148 22 C164 22 176 29 188 39 L130 40 Z";

    public CarSilhouette(String hexColor, double width) {
        Color base = safeColor(hexColor);
        double scale = width / 240.0;

        // Brillo de color en el suelo
        Line glow = new Line(30, 70, 210, 70);
        glow.setStroke(base.deriveColor(0, 1, 1.4, 0.9));
        glow.setStrokeWidth(4);
        glow.setEffect(new DropShadow(22, base.deriveColor(0, 1, 1.5, 1)));

        // Carrocería con degradado para dar volumen
        SVGPath body = new SVGPath();
        body.setContent(BODY);
        body.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, base.deriveColor(0, 1, 1.35, 1)),
                new Stop(0.55, base),
                new Stop(1, base.deriveColor(0, 1, 0.55, 1))));
        body.setStroke(Color.web("#ffffff", 0.35));
        body.setStrokeWidth(1.2);

        SVGPath windows = new SVGPath();
        windows.setContent(WINDOWS);
        windows.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#1b1e2b")), new Stop(1, Color.web("#3a4060"))));

        // Línea de carácter lateral
        Line stripe = new Line(40, 50, 205, 50);
        stripe.setStroke(Color.web("#ffffff", 0.25));
        stripe.setStrokeWidth(1);

        Pane canvas = new Pane(glow, body, windows, stripe, wheel(55, 64), wheel(191, 64));
        canvas.setPrefSize(240, 80);
        canvas.setMaxSize(240, 80);
        canvas.setScaleX(scale);
        canvas.setScaleY(scale);

        getChildren().add(canvas);
        setAlignment(Pos.CENTER);
        setMinSize(width, 80 * scale + 10);
        setPrefSize(width, 80 * scale + 10);
    }

    // Rueda con neumático, llanta y buje
    private static Pane wheel(double cx, double cy) {
        Circle tyre = new Circle(cx, cy, 16, Color.web("#0b0b10"));
        tyre.setStroke(Color.web("#2a2a35"));
        tyre.setStrokeWidth(2);
        Circle rim = new Circle(cx, cy, 10, Color.web("#c9ccd6"));
        rim.setStroke(Color.web("#7c8090"));
        Circle hub = new Circle(cx, cy, 3, Color.web("#3a3d4a"));
        Pane p = new Pane(tyre, rim, hub);
        p.setPickOnBounds(false);
        return p;
    }

    private static Color safeColor(String hex) {
        try {
            return Color.web(hex);
        } catch (Exception e) {
            return Color.web("#ff2e88");
        }
    }
}
