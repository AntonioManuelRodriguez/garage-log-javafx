/**
 * Garage Log - Pantalla "Mi garaje" con las tarjetas de los coches.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.view;

import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.ModStatus;
import es.amrp.garagelog.model.Modification;
import es.amrp.garagelog.service.ExportService;
import es.amrp.garagelog.ui.AppContext;
import es.amrp.garagelog.ui.component.CarSilhouette;
import es.amrp.garagelog.ui.component.Icons;
import es.amrp.garagelog.ui.dialog.CarDialog;
import es.amrp.garagelog.ui.dialog.Confirm;
import es.amrp.garagelog.util.Fmt;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Muestra cada coche como una tarjeta con su silueta, datos técnicos y lo invertido.
 */
public class GarageView extends BaseView {

    private final FlowPane grid = new FlowPane(18, 18);

    public GarageView(AppContext ctx) {
        super(ctx);
        Button add = primary("Añadir coche", Icons.ADD);
        add.setOnAction(e -> addCar());
        grid.getStyleClass().add("car-grid");
        content.getChildren().addAll(
                header("Mi garaje", "Tus coches, sus especificaciones y todo lo que llevas invertido", add),
                grid);
    }

    @Override
    public void refresh() {
        grid.getChildren().clear();
        List<Car> cars = ctx.service().allCars();
        if (cars.isEmpty()) {
            grid.getChildren().add(empty("El garaje está vacío. Pulsa «Añadir coche» para empezar."));
            return;
        }
        for (Car c : cars) {
            grid.getChildren().add(carCard(c));
        }
    }

    // Tarjeta de un coche
    private VBox carCard(Car c) {
        // Zona superior con la silueta sobre un fondo degradado
        StackPane hero = new StackPane(new CarSilhouette(c.color(), 300));
        hero.getStyleClass().add("car-hero");
        Label plate = new Label(c.plate() == null || c.plate().isBlank() ? "SIN MATRÍCULA" : c.plate());
        plate.getStyleClass().add("plate");
        StackPane.setAlignment(plate, Pos.TOP_RIGHT);
        hero.getChildren().add(plate);

        Label brand = new Label(c.brand().toUpperCase());
        brand.getStyleClass().add("car-brand");
        Label name = new Label(c.model() + (c.version() == null || c.version().isBlank() ? "" : " " + c.version()));
        name.getStyleClass().add("car-name");
        name.setWrapText(true);

        HBox specs = new HBox(8,
                spec(Icons.CALENDAR, String.valueOf(c.year())),
                spec(Icons.BOLT, c.horsepower() + " CV"),
                spec(Icons.GAUGE, Fmt.km(c.mileage())));
        Label engine = new Label(c.engine() == null || c.engine().isBlank() ? "Motor sin especificar" : "Motor " + c.engine());
        engine.getStyleClass().add("row-sub");

        // Números de inversión
        List<Modification> mods = ctx.service().modsOf(c.id());
        long installed = mods.stream().filter(m -> m.status() == ModStatus.INSTALLED).count();
        VBox spent = metric("INVERTIDO", Fmt.moneyShort(ctx.service().totalSpent(c.id())), "metric-accent");
        VBox modsM = metric("MODS", installed + " / " + mods.size(), "");
        VBox maint = metric("REVISIONES", String.valueOf(ctx.service().maintenanceOf(c.id()).size()), "");
        HBox metrics = new HBox(22, spent, modsM, maint);
        metrics.getStyleClass().add("car-metrics");

        // Acciones
        Button viewMods = new Button("Ver mods");
        viewMods.getStyleClass().add("btn-secondary");
        viewMods.setOnAction(e -> ctx.showModsOf(c));
        Button edit = iconButton(Icons.EDIT, "Editar coche", "");
        edit.setOnAction(e -> editCar(c));
        Button export = iconButton(Icons.DOWNLOAD, "Exportar historial a CSV", "");
        export.setOnAction(e -> exportCar(c));
        Button del = iconButton(Icons.DELETE, "Borrar coche", "btn-icon-danger");
        del.setOnAction(e -> deleteCar(c));
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox actions = new HBox(8, viewMods, sp, edit, export, del);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox body = new VBox(10, new VBox(2, brand, name), specs, engine, metrics, actions);
        body.getStyleClass().add("car-body");

        VBox card = new VBox(hero, body);
        card.getStyleClass().add("car-card");
        card.setPrefWidth(340);
        return card;
    }

    private static HBox spec(String icon, String text) {
        Label l = new Label(text);
        HBox h = new HBox(6, Icons.of(icon, 14, "icon-muted"), l);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("spec-chip");
        return h;
    }

    private static VBox metric(String title, String value, String extra) {
        Label t = new Label(title);
        t.getStyleClass().add("metric-title");
        Label v = new Label(value);
        v.getStyleClass().addAll("metric-value", extra);
        return new VBox(2, t, v);
    }

    // --------------------------------------------------------------- Acciones

    private void addCar() {
        CarDialog.show(ctx.window(), null).ifPresent(c -> safely(() -> {
            ctx.service().save(c);
            ctx.dataChanged();
            ctx.toast(c.displayName() + " añadido al garaje", false);
        }));
    }

    private void editCar(Car c) {
        CarDialog.show(ctx.window(), c).ifPresent(updated -> safely(() -> {
            ctx.service().save(updated);
            ctx.dataChanged();
            ctx.toast("Cambios guardados", false);
        }));
    }

    private void deleteCar(Car c) {
        if (Confirm.delete(ctx.window(), c.displayName(),
                "Se borrarán también todas sus modificaciones y mantenimientos. No se puede deshacer.")) {
            safely(() -> {
                ctx.service().deleteCar(c.id());
                ctx.dataChanged();
                ctx.toast(c.displayName() + " borrado", false);
            });
        }
    }

    private void exportCar(Car c) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exportar historial");
        fc.setInitialFileName(ExportService.suggestedFileName(c));
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (Excel)", "*.csv"));
        File f = fc.showSaveDialog(ctx.window());
        if (f == null) {
            return;
        }
        try {
            int rows = ctx.export().exportCarHistory(c, f.toPath());
            ctx.toast("Exportadas " + rows + " filas a " + f.getName(), false);
        } catch (IOException ex) {
            ctx.toast("No se pudo exportar: " + ex.getMessage(), true);
        }
    }
}
