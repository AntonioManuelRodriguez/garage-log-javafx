/**
 * Garage Log - Pantalla de inicio (dashboard).
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.view;

import es.amrp.garagelog.model.AlertLevel;
import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.MaintenanceAlert;
import es.amrp.garagelog.model.Modification;
import es.amrp.garagelog.service.GarageService;
import es.amrp.garagelog.ui.AppContext;
import es.amrp.garagelog.ui.Page;
import es.amrp.garagelog.ui.component.Badge;
import es.amrp.garagelog.ui.component.Icons;
import es.amrp.garagelog.ui.component.StatCard;
import es.amrp.garagelog.util.Fmt;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Resumen del garaje: indicadores, gasto reciente, avisos y últimas modificaciones.
 */
public class DashboardView extends BaseView {

    private final StatCard carsCard = new StatCard("Coches", Icons.CAR, "pink");
    private final StatCard spentCard = new StatCard("Inversión total", Icons.WALLET, "purple");
    private final StatCard modsCard = new StatCard("Mods instaladas", Icons.BOLT, "cyan");
    private final StatCard alertsCard = new StatCard("Avisos", Icons.WARNING, "amber");

    private final VBox alertsList = new VBox(10);
    private final VBox modsList = new VBox(8);
    private final BarChart<String, Number> chart;

    public DashboardView(AppContext ctx) {
        super(ctx);

        Button add = primary("Nueva modificación", Icons.ADD);
        add.setOnAction(e -> ctx.navigate(Page.MODS));

        HBox stats = new HBox(16, carsCard, spentCard, modsCard, alertsCard);

        // Gráfica de barras del gasto de los últimos 6 meses
        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        y.setTickLabelFormatter(Fmt.axisEuros());
        chart = new BarChart<>(x, y);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(270);
        chart.setBarGap(4);
        chart.setCategoryGap(26);
        chart.getStyleClass().add("neon-chart");

        VBox chartCard = card("Gasto de los últimos 6 meses", chart);
        VBox alertsCardBox = card("Próximos mantenimientos", alertsList);
        HBox.setHgrow(chartCard, Priority.ALWAYS);
        alertsCardBox.setPrefWidth(400);
        alertsCardBox.setMinWidth(380);
        HBox middle = new HBox(16, chartCard, alertsCardBox);

        Button seeAll = new Button("Ver todas →");
        seeAll.getStyleClass().add("link");
        seeAll.setOnAction(e -> ctx.navigate(Page.MODS));
        VBox modsCardBox = card("Últimas modificaciones", modsList);
        modsCardBox.getChildren().add(seeAll);

        content.getChildren().addAll(
                header("Bienvenido al garaje", "Todo lo que le has hecho a tus coches, en un vistazo", add),
                stats, middle, modsCardBox);
    }

    @Override
    public void refresh() {
        GarageService s = ctx.service();
        List<Car> cars = s.allCars();
        List<Modification> mods = s.allMods();
        List<MaintenanceAlert> pending = s.pendingAlerts();

        int totalHp = cars.stream().mapToInt(Car::horsepower).sum();
        carsCard.set(String.valueOf(cars.size()), Fmt.number(totalHp) + " CV en total");
        spentCard.set(Fmt.moneyShort(s.totalSpent()), "Wishlist pendiente: " + Fmt.moneyShort(s.wishlistTotal()));
        modsCard.set(String.valueOf(s.installedModsCount()), "de " + mods.size() + " registradas");
        long overdue = pending.stream().filter(a -> a.level() == AlertLevel.OVERDUE).count();
        alertsCard.set(String.valueOf(pending.size()),
                overdue == 0 ? "Nada vencido, todo en orden" : overdue + " vencido" + (overdue > 1 ? "s" : ""));

        // Gráfica
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<YearMonth, Double> e : s.spentByMonth(6).entrySet()) {
            series.getData().add(new XYChart.Data<>(Fmt.monthShort(e.getKey()), e.getValue()));
        }
        chart.getData().setAll(List.of(series));

        // Avisos (los 5 más urgentes)
        alertsList.getChildren().clear();
        List<MaintenanceAlert> top = s.maintenanceAlerts().stream().limit(4).collect(Collectors.toList());
        if (top.isEmpty()) {
            alertsList.getChildren().add(empty("Registra un mantenimiento y aquí verás cuándo toca el siguiente."));
        }
        for (MaintenanceAlert a : top) {
            alertsList.getChildren().add(alertRow(a));
        }

        // Últimas 5 modificaciones
        modsList.getChildren().clear();
        if (mods.isEmpty()) {
            modsList.getChildren().add(empty("Todavía no hay modificaciones."));
        }
        Map<Integer, Car> byId = cars.stream().collect(Collectors.toMap(Car::id, c -> c));
        mods.stream().filter(m -> m.date() != null).limit(5)
                .forEach(m -> modsList.getChildren().add(modRow(m, byId.get(m.carId()))));
    }

    // Fila de aviso: icono, tipo + coche, resumen y etiqueta de urgencia
    private HBox alertRow(MaintenanceAlert a) {
        Label type = new Label(a.maintenance().type().label());
        type.getStyleClass().add("row-title");
        Label car = new Label(a.car().displayName());
        car.getStyleClass().add("row-sub");
        Label when = new Label(a.summary());
        when.getStyleClass().add("row-when");
        VBox texts = new VBox(2, type, car, when);
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox row = new HBox(12, Icons.of(Icons.WRENCH, 18, "icon-muted"), texts, sp,
                new Badge(a.level().label(), a.level().styleClass()));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("list-row");
        return row;
    }

    // Fila de modificación: categoría, nombre, coche, fecha y precio
    private HBox modRow(Modification m, Car car) {
        Label name = new Label(m.name());
        name.getStyleClass().add("row-title");
        Label sub = new Label((car == null ? "" : car.displayName()) + "  ·  " + Fmt.date(m.date()));
        sub.getStyleClass().add("row-sub");
        VBox texts = new VBox(2, name, sub);
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label cost = new Label(Fmt.money(m.cost()));
        cost.getStyleClass().add("row-amount");
        Badge cat = Badge.colored(m.category().label(), m.category().color());
        cat.setMinWidth(120);
        HBox row = new HBox(14, cat, texts, sp, new Badge(m.status().label(), m.status().styleClass()), cost);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("list-row");
        return row;
    }
}
