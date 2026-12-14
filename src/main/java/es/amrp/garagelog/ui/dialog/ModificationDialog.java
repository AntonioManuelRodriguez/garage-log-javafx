/**
 * Garage Log - Formulario de modificación.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.dialog;

import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.ModCategory;
import es.amrp.garagelog.model.ModStatus;
import es.amrp.garagelog.model.Modification;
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
 * Alta y edición de una modificación.
 */
public final class ModificationDialog {

    private ModificationDialog() {
    }

    /**
     * @param cars       coches entre los que elegir
     * @param existing   modificación a editar, o null para crear una nueva
     * @param defaultCar coche preseleccionado al crear (puede ser null)
     */
    public static Optional<Modification> show(Window owner, List<Car> cars, Modification existing, Car defaultCar) {
        if (cars.isEmpty()) {
            throw new IllegalStateException("Primero añade un coche al garaje");
        }
        boolean edit = existing != null;

        ComboBox<Car> car = new ComboBox<>();
        car.getItems().setAll(cars);
        ComboBox<ModCategory> category = new ComboBox<>();
        category.getItems().setAll(ModCategory.values());
        ComboBox<ModStatus> status = new ComboBox<>();
        status.getItems().setAll(ModStatus.values());

        TextField name = FormDialog.text(edit ? existing.name() : "", "Escape, reprogramación, subwoofer...");
        TextField brand = FormDialog.text(edit ? existing.brand() : "", "Marca de la pieza");
        TextField cost = FormDialog.text(edit ? String.format(Locale.forLanguageTag("es-ES"), "%.2f", existing.cost()) : "", "149,90");
        DatePicker date = new DatePicker(edit ? existing.date() : LocalDate.now());
        TextField workshop = FormDialog.text(edit ? existing.workshop() : "", "Vacío si lo montaste tú");
        TextArea notes = new TextArea(edit ? existing.notes() : "");
        notes.setPrefRowCount(3);
        notes.setWrapText(true);

        if (edit) {
            cars.stream().filter(c -> c.id() == existing.carId()).findFirst().ifPresent(car::setValue);
            category.setValue(existing.category());
            status.setValue(existing.status());
        } else {
            car.setValue(defaultCar != null ? defaultCar : cars.get(0));
            category.setValue(ModCategory.ENGINE);
            status.setValue(ModStatus.INSTALLED);
        }
        // En la wishlist la fecha no tiene sentido
        status.valueProperty().addListener((o, a, b) -> date.setDisable(b == ModStatus.WISHLIST));
        date.setDisable(status.getValue() == ModStatus.WISHLIST);

        FormDialog<Modification> form = new FormDialog<Modification>(owner,
                edit ? "Editar modificación" : "Nueva modificación",
                "Piezas, mejoras y caprichos")
                .field("Coche *", car)
                .field("Nombre *", name)
                .field("Categoría", category)
                .field("Marca", brand)
                .field("Precio (€)", cost)
                .field("Estado", status)
                .field("Fecha", date)
                .field("Taller", workshop)
                .field("Notas", notes);

        return form.showAndWait(() -> new Modification(
                edit ? existing.id() : 0,
                car.getValue().id(),
                FormDialog.required(name, "Nombre"),
                category.getValue(),
                brand.getText().trim(),
                FormDialog.decimal(cost, "Precio"),
                status.getValue() == ModStatus.WISHLIST ? null : date.getValue(),
                status.getValue(),
                workshop.getText().trim(),
                notes.getText().trim()));
    }
}
