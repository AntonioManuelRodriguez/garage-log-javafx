/**
 * Garage Log - Formulario de coche.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.dialog;

import es.amrp.garagelog.model.Car;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Window;

import java.util.Optional;

/**
 * Alta y edición de un coche.
 */
public final class CarDialog {

    private CarDialog() {
    }

    /**
     * @param existing coche a editar, o null para crear uno nuevo
     */
    public static Optional<Car> show(Window owner, Car existing) {
        boolean edit = existing != null;
        Car c = edit ? existing : new Car(0, "", "", "", java.time.Year.now().getValue(), "", 0, 0, "", "#ff2e88", "");

        TextField brand = FormDialog.text(c.brand(), "Mercedes-Benz, Toyota, BMW...");
        TextField model = FormDialog.text(c.model(), "Clase B, Supra, M3...");
        TextField version = FormDialog.text(c.version(), "180 CDI, RZ, Competition...");
        TextField year = FormDialog.text(edit ? String.valueOf(c.year()) : "", "2005");
        TextField engine = FormDialog.text(c.engine(), "2.0 CDI, 2JZ-GTE...");
        TextField hp = FormDialog.text(edit ? String.valueOf(c.horsepower()) : "", "109");
        TextField km = FormDialog.text(edit ? String.valueOf(c.mileage()) : "", "248500");
        TextField plate = FormDialog.text(c.plate(), "1234 BCD");
        ColorPicker color = new ColorPicker(Color.web(c.color()));
        TextArea notes = new TextArea(c.notes());
        notes.setPrefRowCount(3);
        notes.setWrapText(true);

        FormDialog<Car> form = new FormDialog<Car>(owner,
                edit ? "Editar coche" : "Nuevo coche",
                edit ? c.fullName() : "Añade un coche a tu garaje")
                .field("Marca *", brand)
                .field("Modelo *", model)
                .field("Versión", version)
                .field("Año *", year)
                .field("Motor", engine)
                .field("Potencia (CV)", hp)
                .field("Kilómetros", km)
                .field("Matrícula", plate)
                .field("Color", color)
                .field("Notas", notes);

        return form.showAndWait(() -> new Car(
                c.id(),
                FormDialog.required(brand, "Marca"),
                FormDialog.required(model, "Modelo"),
                version.getText().trim(),
                FormDialog.integer(year, "Año"),
                engine.getText().trim(),
                FormDialog.integer(hp, "Potencia"),
                FormDialog.integer(km, "Kilómetros"),
                plate.getText().trim().toUpperCase(),
                toHex(color.getValue()),
                notes.getText().trim()));
    }

    // Color de JavaFX → "#rrggbb"
    private static String toHex(Color c) {
        return String.format("#%02x%02x%02x",
                Math.round(c.getRed() * 255), Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255));
    }
}
