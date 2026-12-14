/**
 * Garage Log - Pantalla de modificaciones.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.view;

import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.ModCategory;
import es.amrp.garagelog.model.ModStatus;
import es.amrp.garagelog.model.Modification;
import es.amrp.garagelog.ui.AppContext;
import es.amrp.garagelog.ui.component.Badge;
import es.amrp.garagelog.ui.component.Icons;
import es.amrp.garagelog.ui.dialog.Confirm;
import es.amrp.garagelog.ui.dialog.ModificationDialog;
import es.amrp.garagelog.util.Fmt;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Tabla de modificaciones con filtros por coche, categoría, estado y búsqueda por texto.
 */
public class ModificationsView extends BaseView {

    /** Elemento ficticio del combo para "todos los coches". */
    private static final Car ALL_CARS = new Car(-1, "Todos", "los coches", "", 0, "", 0, 0, "", "#000000", "");
    private static final String ALL_CATEGORIES = "Todas las categorías";

    private final ObservableList<Modification> data = FXCollections.observableArrayList();
    private final FilteredList<Modification> filtered = new FilteredList<>(data);
    private final TableView<Modification> table = new TableView<>(filtered);

    private final ComboBox<Car> carFilter = new ComboBox<>();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final ToggleGroup statusGroup = new ToggleGroup();
    private final TextField search = new TextField();
    private final Label summary = new Label();

    private Map<Integer, Car> carsById = Map.of();

    public ModificationsView(AppContext ctx) {
        super(ctx);

        Button add = primary("Nueva modificación", Icons.ADD);
        add.setOnAction(e -> create());

        // ---------------------------------------------------------- Filtros
        carFilter.setPrefWidth(250);
        categoryFilter.getItems().add(ALL_CATEGORIES);
        for (ModCategory c : ModCategory.values()) {
            categoryFilter.getItems().add(c.label());
        }
        categoryFilter.setValue(ALL_CATEGORIES);
        categoryFilter.setPrefWidth(200);
        search.setPromptText("Buscar pieza, marca o taller...");
        search.setPrefWidth(240);

        HBox statusBar = new HBox(0,
                statusToggle("Todas", null),
                statusToggle("Instaladas", ModStatus.INSTALLED),
                statusToggle("Compradas", ModStatus.PURCHASED),
                statusToggle("Wishlist", ModStatus.WISHLIST));
        statusBar.getStyleClass().add("segmented");
        statusGroup.getToggles().get(0).setSelected(true);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox filters = new HBox(12, carFilter, categoryFilter, statusBar, sp, search);
        filters.setAlignment(Pos.CENTER_LEFT);

        carFilter.valueProperty().addListener((o, a, b) -> applyFilter());
        categoryFilter.valueProperty().addListener((o, a, b) -> applyFilter());
        statusGroup.selectedToggleProperty().addListener((o, a, b) -> {
            if (b == null) {
                a.setSelected(true); // Siempre tiene que haber uno marcado
            } else {
                applyFilter();
            }
        });
        search.textProperty().addListener((o, a, b) -> applyFilter());

        buildTable();

        // ----------------------------------------------------- Pie de tabla
        Button edit = secondary("Editar", Icons.EDIT);
        edit.setOnAction(e -> editSelected());
        Button del = secondary("Borrar", Icons.DELETE);
        del.getStyleClass().add("btn-danger-outline");
        del.setOnAction(e -> deleteSelected());
        edit.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        del.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        summary.getStyleClass().add("table-summary");
        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);
        HBox footer = new HBox(10, summary, sp2, edit, del);
        footer.setAlignment(Pos.CENTER_LEFT);

        VBox tableCard = new VBox(14, filters, table, footer);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setPrefHeight(560);

        content.getChildren().addAll(
                header("Modificaciones", "Lo instalado, lo comprado y lo que tienes en la lista de deseos", add),
                tableCard);
    }

    /** Selecciona un coche en el filtro (desde el botón "Ver mods" del garaje). */
    public void filterByCar(Car car) {
        refresh();
        carFilter.getItems().stream().filter(c -> c.id() == car.id()).findFirst().ifPresent(carFilter::setValue);
    }

    @Override
    public void refresh() {
        List<Car> cars = ctx.service().allCars();
        carsById = cars.stream().collect(Collectors.toMap(Car::id, Function.identity()));

        // Mantiene el coche seleccionado si sigue existiendo
        Car selected = carFilter.getValue();
        carFilter.getItems().setAll(ALL_CARS);
        carFilter.getItems().addAll(cars);
        carFilter.setValue(selected != null && carsById.containsKey(selected.id())
                ? carsById.get(selected.id()) : ALL_CARS);

        data.setAll(ctx.service().allMods());
        applyFilter();
    }

    // ----------------------------------------------------------------- Tabla

    private void buildTable() {
        table.getStyleClass().add("garage-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(empty("No hay modificaciones con estos filtros"));

        TableColumn<Modification, Modification> name = new TableColumn<>("Pieza / trabajo");
        name.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        name.setCellFactory(col -> graphicCell(m -> {
            Label n = new Label(m.name());
            n.getStyleClass().add("cell-title");
            Label b = new Label(m.brand() == null || m.brand().isBlank() ? "—" : m.brand());
            b.getStyleClass().add("cell-sub");
            return new VBox(1, n, b);
        }));
        name.setPrefWidth(260);

        TableColumn<Modification, String> car = new TableColumn<>("Coche");
        car.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(carName(c.getValue().carId())));
        car.setPrefWidth(160);

        TableColumn<Modification, Modification> cat = new TableColumn<>("Categoría");
        cat.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        cat.setCellFactory(col -> graphicCell(m -> Badge.colored(m.category().label(), m.category().color())));
        cat.setComparator(Comparator.comparing(Modification::category));
        cat.setPrefWidth(130);

        TableColumn<Modification, Modification> status = new TableColumn<>("Estado");
        status.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        status.setCellFactory(col -> graphicCell(m -> new Badge(m.status().label(), m.status().styleClass())));
        status.setComparator(Comparator.comparing(Modification::status));
        status.setPrefWidth(110);

        TableColumn<Modification, LocalDate> date = new TableColumn<>("Fecha");
        date.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().date()));
        date.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate d, boolean emptyCell) {
                super.updateItem(d, emptyCell);
                setText(emptyCell ? null : Fmt.date(d));
            }
        });
        date.setComparator(Comparator.nullsFirst(Comparator.naturalOrder()));
        date.setPrefWidth(100);

        TableColumn<Modification, String> shop = new TableColumn<>("Taller");
        shop.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                c.getValue().workshop() == null || c.getValue().workshop().isBlank() ? "Montaje propio" : c.getValue().workshop()));
        shop.setPrefWidth(170);

        TableColumn<Modification, Double> cost = new TableColumn<>("Precio");
        cost.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().cost()));
        cost.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double v, boolean emptyCell) {
                super.updateItem(v, emptyCell);
                setText(emptyCell || v == null ? null : Fmt.money(v));
            }
        });
        cost.getStyleClass().add("col-right");
        cost.setPrefWidth(110);

        table.getColumns().setAll(List.of(name, car, cat, status, date, shop, cost));
        columnWeights(table, 30, 16, 14, 11, 10, 17, 11);

        // Doble clic para editar
        table.setRowFactory(tv -> {
            TableRow<Modification> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    edit(row.getItem());
                }
            });
            return row;
        });
    }

    // Celda que pinta un nodo (badge, texto doble...) en vez de texto
    private static TableCell<Modification, Modification> graphicCell(Function<Modification, Node> f) {
        return new TableCell<>() {
            @Override
            protected void updateItem(Modification m, boolean emptyCell) {
                super.updateItem(m, emptyCell);
                setText(null);
                setGraphic(emptyCell || m == null ? null : f.apply(m));
            }
        };
    }

    private ToggleButton statusToggle(String text, ModStatus status) {
        ToggleButton t = new ToggleButton(text);
        t.setUserData(status);
        t.setToggleGroup(statusGroup);
        t.getStyleClass().add("segment");
        return t;
    }

    private String carName(int carId) {
        Car c = carsById.get(carId);
        return c == null ? "?" : c.displayName();
    }

    // ---------------------------------------------------------------- Filtros

    private void applyFilter() {
        Car car = carFilter.getValue();
        String cat = categoryFilter.getValue();
        ModStatus st = statusGroup.getSelectedToggle() == null ? null : (ModStatus) statusGroup.getSelectedToggle().getUserData();
        String q = search.getText() == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);

        filtered.setPredicate(m ->
                (car == null || car.id() == -1 || m.carId() == car.id())
                        && (cat == null || cat.equals(ALL_CATEGORIES) || m.category().label().equals(cat))
                        && (st == null || m.status() == st)
                        && (q.isEmpty() || contains(m.name(), q) || contains(m.brand(), q) || contains(m.workshop(), q)));

        double spent = filtered.stream().filter(Modification::isSpent).mapToDouble(Modification::cost).sum();
        double wish = filtered.stream().filter(m -> !m.isSpent()).mapToDouble(Modification::cost).sum();
        summary.setText(filtered.size() + " modificaciones  ·  Gastado " + Fmt.money(spent)
                + "  ·  Wishlist " + Fmt.money(wish));
    }

    private static boolean contains(String s, String q) {
        return s != null && s.toLowerCase(Locale.ROOT).contains(q);
    }

    // ---------------------------------------------------------------- Acciones

    private Car currentCarOrNull() {
        Car c = carFilter.getValue();
        return c == null || c.id() == -1 ? null : c;
    }

    private void create() {
        safely(() -> ModificationDialog.show(ctx.window(), ctx.service().allCars(), null, currentCarOrNull())
                .ifPresent(m -> {
                    ctx.service().save(m);
                    ctx.dataChanged();
                    ctx.toast("Modificación «" + m.name() + "» guardada", false);
                }));
    }

    private void edit(Modification m) {
        safely(() -> ModificationDialog.show(ctx.window(), ctx.service().allCars(), m, null)
                .ifPresent(updated -> {
                    ctx.service().save(updated);
                    ctx.dataChanged();
                    ctx.toast("Cambios guardados", false);
                }));
    }

    private void editSelected() {
        Modification m = table.getSelectionModel().getSelectedItem();
        if (m != null) {
            edit(m);
        }
    }

    private void deleteSelected() {
        Modification m = table.getSelectionModel().getSelectedItem();
        if (m != null && Confirm.delete(ctx.window(), "«" + m.name() + "»", "Esta modificación se borrará del historial.")) {
            safely(() -> {
                ctx.service().deleteMod(m.id());
                ctx.dataChanged();
                ctx.toast("Modificación borrada", false);
            });
        }
    }
}
