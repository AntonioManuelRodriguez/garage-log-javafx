/**
 * Garage Log - Pantalla de mantenimiento.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.view;

import es.amrp.garagelog.model.AlertLevel;
import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.Maintenance;
import es.amrp.garagelog.model.MaintenanceAlert;
import es.amrp.garagelog.ui.AppContext;
import es.amrp.garagelog.ui.component.Badge;
import es.amrp.garagelog.ui.component.Icons;
import es.amrp.garagelog.ui.dialog.Confirm;
import es.amrp.garagelog.ui.dialog.MaintenanceDialog;
import es.amrp.garagelog.util.Fmt;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Historial de mantenimientos con tarjetas de aviso arriba para lo que toca pronto.
 */
public class MaintenanceView extends BaseView {

    private final HBox alertCards = new HBox(16);
    private final TableView<Maintenance> table = new TableView<>();
    private final Label summary = new Label();

    private Map<Integer, Car> carsById = Map.of();
    private Map<Integer, MaintenanceAlert> alertByMaintenanceId = Map.of();

    public MaintenanceView(AppContext ctx) {
        super(ctx);
        Button add = primary("Registrar mantenimiento", Icons.ADD);
        add.setOnAction(e -> create());

        buildTable();

        Button edit = secondary("Editar", Icons.EDIT);
        edit.setOnAction(e -> editSelected());
        Button del = secondary("Borrar", Icons.DELETE);
        del.getStyleClass().add("btn-danger-outline");
        del.setOnAction(e -> deleteSelected());
        edit.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        del.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        summary.getStyleClass().add("table-summary");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox footer = new HBox(10, summary, sp, edit, del);
        footer.setAlignment(Pos.CENTER_LEFT);

        table.setPrefHeight(440);
        VBox tableCard = card("Historial", new VBox(14, table, footer));

        content.getChildren().addAll(
                header("Mantenimiento", "Revisiones, ITV y averías. Te avisa antes de que toque", add),
                alertCards, tableCard);
    }

    @Override
    public void refresh() {
        carsById = ctx.service().allCars().stream().collect(Collectors.toMap(Car::id, Function.identity()));
        List<MaintenanceAlert> alerts = ctx.service().maintenanceAlerts();
        alertByMaintenanceId = alerts.stream().collect(Collectors.toMap(a -> a.maintenance().id(), a -> a));

        // Tarjetas de aviso: las 4 más urgentes
        alertCards.getChildren().clear();
        List<MaintenanceAlert> pending = alerts.stream().filter(a -> a.level() != AlertLevel.OK).limit(4).toList();
        if (pending.isEmpty()) {
            HBox ok = new HBox(12, Icons.of(Icons.CHECK, 22, "icon-ok"),
                    new Label("Todo al día. No hay revisiones vencidas ni próximas."));
            ok.getStyleClass().addAll("card", "all-good");
            ok.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(ok, Priority.ALWAYS);
            alertCards.getChildren().add(ok);
        }
        for (MaintenanceAlert a : pending) {
            alertCards.getChildren().add(alertCard(a));
        }

        List<Maintenance> all = ctx.service().allMaintenance();
        table.setItems(FXCollections.observableArrayList(all));
        double total = all.stream().mapToDouble(Maintenance::cost).sum();
        summary.setText(all.size() + " registros  ·  Total en mantenimiento " + Fmt.money(total));
    }

    // Tarjeta de aviso con borde de color según urgencia
    private VBox alertCard(MaintenanceAlert a) {
        Badge level = new Badge(a.level().label(), a.level().styleClass());
        Label type = new Label(a.maintenance().type().label());
        type.getStyleClass().add("alert-type");
        type.setWrapText(true);
        Label car = new Label(a.car().displayName());
        car.getStyleClass().add("row-sub");
        Label when = new Label(a.summary());
        when.getStyleClass().add("alert-when");
        when.setWrapText(true);
        String next = a.maintenance().nextDate() == null ? "" : "Fecha límite: " + Fmt.date(a.maintenance().nextDate());
        Label nextL = new Label(next);
        nextL.getStyleClass().add("row-sub");
        VBox box = new VBox(6, level, type, car, when, nextL);
        box.getStyleClass().addAll("card", "alert-card", "alert-card-" + a.level().name().toLowerCase());
        HBox.setHgrow(box, Priority.ALWAYS);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setPrefWidth(260);
        return box;
    }

    private void buildTable() {
        table.getStyleClass().add("garage-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(empty("Aún no has registrado ningún mantenimiento"));

        // La columna guarda la fecha real (para ordenar bien) y la pinta en formato dd/MM/yyyy
        TableColumn<Maintenance, java.time.LocalDate> date = new TableColumn<>("Fecha");
        date.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().date()));
        date.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(java.time.LocalDate d, boolean emptyCell) {
                super.updateItem(d, emptyCell);
                setText(emptyCell ? null : Fmt.date(d));
            }
        });

        TableColumn<Maintenance, String> car = new TableColumn<>("Coche");
        car.setCellValueFactory(c -> {
            Car cc = carsById.get(c.getValue().carId());
            return new ReadOnlyObjectWrapper<>(cc == null ? "?" : cc.displayName());
        });

        TableColumn<Maintenance, String> type = new TableColumn<>("Tipo");
        type.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().type().label()));

        TableColumn<Maintenance, String> km = new TableColumn<>("Km");
        km.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(Fmt.km(c.getValue().mileage())));

        TableColumn<Maintenance, String> cost = new TableColumn<>("Coste");
        cost.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(Fmt.money(c.getValue().cost())));
        cost.getStyleClass().add("col-right");

        TableColumn<Maintenance, String> next = new TableColumn<>("Próxima revisión");
        next.setCellValueFactory(c -> {
            Maintenance m = c.getValue();
            String d = m.nextDate() == null ? "" : Fmt.date(m.nextDate());
            String k = m.nextMileage() == 0 ? "" : Fmt.km(m.nextMileage());
            return new ReadOnlyObjectWrapper<>(d.isEmpty() && k.isEmpty() ? "—" : String.join("  ·  ",
                    List.of(d, k).stream().filter(s -> !s.isEmpty()).toList()));
        });

        // Estado: solo los registros que son el último de su tipo tienen aviso
        TableColumn<Maintenance, Maintenance> state = new TableColumn<>("Estado");
        state.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        state.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Maintenance m, boolean emptyCell) {
                super.updateItem(m, emptyCell);
                setText(null);
                if (emptyCell || m == null) {
                    setGraphic(null);
                    return;
                }
                MaintenanceAlert a = alertByMaintenanceId.get(m.id());
                setGraphic(a == null ? new Badge("Histórico", "status-history") : new Badge(a.level().label(), a.level().styleClass()));
            }
        });

        TableColumn<Maintenance, String> notes = new TableColumn<>("Notas");
        notes.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().notes()));

        table.getColumns().setAll(List.of(date, car, type, km, cost, next, state, notes));
        columnWeights(table, 10, 16, 19, 11, 10, 19, 9, 18);

        table.setRowFactory(tv -> {
            TableRow<Maintenance> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    edit(row.getItem());
                }
            });
            return row;
        });
    }

    // --------------------------------------------------------------- Acciones

    private void create() {
        safely(() -> MaintenanceDialog.show(ctx.window(), ctx.service().allCars(), null, null).ifPresent(m -> {
            ctx.service().save(m);
            ctx.dataChanged();
            ctx.toast(m.type().label() + " registrado", false);
        }));
    }

    private void edit(Maintenance m) {
        safely(() -> MaintenanceDialog.show(ctx.window(), ctx.service().allCars(), m, null).ifPresent(updated -> {
            ctx.service().save(updated);
            ctx.dataChanged();
            ctx.toast("Cambios guardados", false);
        }));
    }

    private void editSelected() {
        Maintenance m = table.getSelectionModel().getSelectedItem();
        if (m != null) {
            edit(m);
        }
    }

    private void deleteSelected() {
        Maintenance m = table.getSelectionModel().getSelectedItem();
        if (m != null && Confirm.delete(ctx.window(), "este mantenimiento", m.type().label() + " del " + Fmt.date(m.date()))) {
            safely(() -> {
                ctx.service().deleteMaintenance(m.id());
                ctx.dataChanged();
                ctx.toast("Mantenimiento borrado", false);
            });
        }
    }
}
