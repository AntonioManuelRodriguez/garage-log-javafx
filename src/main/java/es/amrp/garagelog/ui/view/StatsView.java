/**
 * Garage Log - Pantalla de estadísticas.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui.view;

import es.amrp.garagelog.model.ModCategory;
import es.amrp.garagelog.service.GarageService;
import es.amrp.garagelog.ui.AppContext;
import es.amrp.garagelog.ui.component.Icons;
import es.amrp.garagelog.ui.component.StatCard;
import es.amrp.garagelog.util.Fmt;
import javafx.collections.FXCollections;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Gráficas de en qué se va el dinero: por categoría, por mes y por coche.
 */
public class StatsView extends BaseView {

    private final StatCard avgCard = new StatCard("Media mensual", Icons.CALENDAR, "pink");
    private final StatCard peakCard = new StatCard("Mes más caro", Icons.CHART, "purple");
    private final StatCard topCatCard = new StatCard("Categoría top", Icons.STAR, "cyan");
    private final StatCard maintCard = new StatCard("€ / 1.000 km", Icons.GAUGE, "amber");

    private final PieChart pie = new PieChart();
    private final javafx.scene.layout.FlowPane legend = new javafx.scene.layout.FlowPane(18, 10);
    private final BarChart<String, Number> monthly;
    private final BarChart<Number, String> byCar;

    public StatsView(AppContext ctx) {
        super(ctx);

        // Leyenda propia: la de JavaFX no respeta los colores puestos a cada porción
        pie.setLegendVisible(false);
        legend.getStyleClass().add("pie-legend");
        pie.setLabelsVisible(false);
        pie.setAnimated(false);
        pie.setStartAngle(90);
        pie.setPrefHeight(320);
        pie.getStyleClass().add("neon-chart");

        NumberAxis y = new NumberAxis();
        y.setTickLabelFormatter(Fmt.axisEuros());
        monthly = new BarChart<>(new CategoryAxis(), y);
        monthly.setLegendVisible(false);
        monthly.setAnimated(false);
        monthly.setCategoryGap(14);
        monthly.setPrefHeight(320);
        monthly.getStyleClass().addAll("neon-chart", "chart-purple");

        NumberAxis x = new NumberAxis();
        x.setTickLabelFormatter(Fmt.axisEuros());
        byCar = new BarChart<>(x, new CategoryAxis());
        byCar.setLegendVisible(false);
        byCar.setAnimated(false);
        byCar.setCategoryGap(18);
        byCar.setPrefHeight(240);
        byCar.getStyleClass().addAll("neon-chart", "chart-cyan");

        HBox kpis = new HBox(16, avgCard, peakCard, topCatCard, maintCard);
        VBox pieCard = card("Gasto en mods por categoría", new VBox(10, pie, legend));
        VBox monthCard = card("Gasto total por mes (últimos 12 meses)", monthly);
        pieCard.setPrefWidth(440);
        pieCard.setMinWidth(420);
        HBox.setHgrow(monthCard, Priority.ALWAYS);
        HBox row = new HBox(16, pieCard, monthCard);

        content.getChildren().addAll(
                header("Estadísticas", "En qué se te va el dinero (spoiler: en el escape)"),
                kpis, row, card("Inversión por coche", byCar));
    }

    @Override
    public void refresh() {
        GarageService s = ctx.service();

        // ----------------------------------------------------- Tarta categorías
        Map<ModCategory, Double> byCat = s.spentByCategory();
        pie.setData(FXCollections.observableArrayList());
        byCat.entrySet().stream()
                .sorted(Map.Entry.<ModCategory, Double>comparingByValue().reversed())
                .forEach(e -> {
                    PieChart.Data d = new PieChart.Data(e.getKey().label(), e.getValue());
                    pie.getData().add(d);
                    // Cada porción con el color de su categoría
                    String color = e.getKey().color();
                    d.getNode().setStyle("-fx-pie-color: " + color + ";");
                });
        legend.getChildren().clear();
        byCat.entrySet().stream()
                .sorted(Map.Entry.<ModCategory, Double>comparingByValue().reversed())
                .forEach(e -> legend.getChildren().add(legendItem(e.getKey(), e.getValue())));

        // -------------------------------------------------------- Barras meses
        XYChart.Series<String, Number> months = new XYChart.Series<>();
        Map<YearMonth, Double> byMonth = s.spentByMonth(12);
        byMonth.forEach((k, v) -> months.getData().add(new XYChart.Data<>(Fmt.monthShort(k), v)));
        monthly.getData().setAll(List.of(months));

        // ------------------------------------------------------- Barras coches
        XYChart.Series<Number, String> cars = new XYChart.Series<>();
        Map<String, Double> perCar = s.spentByCar();
        // Al revés para que el que más gasta salga arriba
        List<Map.Entry<String, Double>> entries = List.copyOf(perCar.entrySet());
        for (int j = entries.size() - 1; j >= 0; j--) {
            cars.getData().add(new XYChart.Data<>(entries.get(j).getValue(), entries.get(j).getKey()));
        }
        byCar.getData().setAll(List.of(cars));

        // --------------------------------------------------------------- KPIs
        double total12 = byMonth.values().stream().mapToDouble(Double::doubleValue).sum();
        avgCard.set(Fmt.moneyShort(total12 / 12), "Últimos 12 meses");
        Optional<Map.Entry<YearMonth, Double>> peak = byMonth.entrySet().stream().max(Map.Entry.comparingByValue());
        peakCard.set(peak.map(p -> Fmt.moneyShort(p.getValue())).orElse("—"),
                peak.map(p -> Fmt.month(p.getKey())).orElse(""));
        Optional<Map.Entry<ModCategory, Double>> top = byCat.entrySet().stream().max(Map.Entry.comparingByValue());
        topCatCard.set(top.map(t -> t.getKey().label()).orElse("—"),
                top.map(t -> Fmt.moneyShort(t.getValue()) + " invertidos").orElse("Sin datos"));

        // Coste de mantenimiento por cada 1.000 km recorridos entre revisiones
        double maintCost = s.allMaintenance().stream().mapToDouble(m -> m.cost()).sum();
        int kmSpan = s.allCars().stream().mapToInt(c -> {
            int minKm = s.maintenanceOf(c.id()).stream().mapToInt(m -> m.mileage()).min().orElse(c.mileage());
            return Math.max(0, c.mileage() - minKm);
        }).sum();
        maintCard.set(kmSpan == 0 ? "—" : Fmt.money(maintCost / kmSpan * 1000), "Solo mantenimiento");
    }

    // Elemento de la leyenda: cuadradito de color, categoría e importe
    private static HBox legendItem(ModCategory cat, double value) {
        javafx.scene.layout.Region dot = new javafx.scene.layout.Region();
        dot.setMinSize(12, 12);
        dot.setMaxSize(12, 12);
        dot.setStyle("-fx-background-color: " + cat.color() + "; -fx-background-radius: 4;");
        javafx.scene.control.Label name = new javafx.scene.control.Label(cat.label());
        name.getStyleClass().add("legend-name");
        javafx.scene.control.Label amount = new javafx.scene.control.Label(Fmt.moneyShort(value));
        amount.getStyleClass().add("legend-amount");
        HBox h = new HBox(7, dot, name, amount);
        h.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        return h;
    }
}
