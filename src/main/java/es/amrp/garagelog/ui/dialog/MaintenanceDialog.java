/**
 * Garage Log - Formulario de mantenimiento.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.dialog;

import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.Maintenance;
import es.amrp.garagelog.model.MaintenanceType;
import es.amrp.garagelog.service.GarageService;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Window;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Alta y edición de un mantenimiento.
 * Al cambiar el tipo, la fecha o los km, propone automáticamente la próxima revisión.
 */
public final class MaintenanceDialog {

    private MaintenanceDialog() {
    }

    public static Optional<Maintenance> show(Window owner, List<Car> cars, Maintenance existing, Car defaultCar) {
        if (cars.isEmpty()) {
            throw new IllegalStateException("Primero añade un coche al garaje");
        }
        boolean edit = existing != null;

        ComboBox<Car> car = new ComboBox<>();
        car.getItems().setAll(cars);
        ComboBox<MaintenanceType> type = new ComboBox<>();
        type.getItems().setAll(MaintenanceType.values());
        DatePicker date = new DatePicker(edit ? existing.date() : LocalDate.now());
        TextField km = FormDialog.text(edit ? String.valueOf(existing.mileage()) : "", "Km del coche ese día");
        TextField cost = FormDialog.text(edit ? String.format(Locale.forLanguageTag("es-ES"), "%.2f", existing.cost()) : "", "89,90");
        DatePicker nextDate = new DatePicker(edit ? existing.nextDate() : null);
        TextField nextKm = FormDialog.text(edit && existing.nextMileage() > 0 ? String.valueOf(existing.nextMileage()) : "", "Opcional");
        TextArea notes = new TextArea(edit ? existing.notes() : "");
        notes.setPrefRowCount(3);
        notes.setWrapText(true);

        if (edit) {
            cars.stream().filter(c -> c.id() == existing.carId()).findFirst().ifPresent(car::setValue);
            type.setValue(existing.type());
        } else {
            Car c = defaultCar != null ? defaultCar : cars.get(0);
            car.setValue(c);
            type.setValue(MaintenanceType.OIL);
            km.setText(String.valueOf(c.mileage()));
            suggest(type, date, km, nextDate, nextKm);
            // Solo al crear: si cambias algo, recalcula la próxima revisión
            type.valueProperty().addListener((o, a, b) -> suggest(type, date, km, nextDate, nextKm));
            date.valueProperty().addListener((o, a, b) -> suggest(type, date, km, nextDate, nextKm));
            km.focusedProperty().addListener((o, a, focused) -> {
                if (!focused) {
                    suggest(type, date, km, nextDate, nextKm);
                }
            });
            car.valueProperty().addListener((o, a, b) -> {
                km.setText(String.valueOf(b.mileage()));
                suggest(type, date, km, nextDate, nextKm);
            });
        }

        FormDialog<Maintenance> form = new FormDialog<Maintenance>(owner,
                edit ? "Editar mantenimiento" : "Nuevo mantenimiento",
                "La próxima revisión se calcula sola, pero puedes cambiarla")
                .field("Coche *", car)
                .field("Tipo", type)
                .field("Fecha *", date)
                .field("Kilómetros", km)
                .field("Coste (€)", cost)
                .field("Próxima fecha", nextDate)
                .field("Próximos km", nextKm)
                .field("Notas", notes);

        return form.showAndWait(() -> {
            if (date.getValue() == null) {
                throw new IllegalArgumentException("Indica la fecha del mantenimiento");
            }
            return new Maintenance(
                    edit ? existing.id() : 0,
                    car.getValue().id(),
                    type.getValue(),
                    date.getValue(),
                    FormDialog.integer(km, "Kilómetros"),
                    FormDialog.decimal(cost, "Coste"),
                    nextDate.getValue(),
                    FormDialog.integer(nextKm, "Próximos km"),
                    notes.getText().trim());
        });
    }

    // Rellena la próxima fecha y km con los intervalos típicos del tipo elegido
    private static void suggest(ComboBox<MaintenanceType> type, DatePicker date, TextField km,
                                DatePicker nextDate, TextField nextKm) {
        MaintenanceType t = type.getValue();
        nextDate.setValue(GarageService.suggestNextDate(t, date.getValue()));
        int current;
        try {
            current = Integer.parseInt(km.getText().trim().replace(".", ""));
        } catch (NumberFormatException e) {
            current = 0;
        }
        int next = GarageService.suggestNextMileage(t, current);
        nextKm.setText(next == 0 ? "" : String.valueOf(next));
    }
}
