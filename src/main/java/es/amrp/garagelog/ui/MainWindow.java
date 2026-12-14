/**
 * Garage Log - Ventana principal con menú lateral.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui;

import es.amrp.garagelog.model.AlertLevel;
import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.MaintenanceAlert;
import es.amrp.garagelog.service.ExportService;
import es.amrp.garagelog.service.GarageService;
import es.amrp.garagelog.ui.component.Icons;
import es.amrp.garagelog.ui.component.Toast;
import es.amrp.garagelog.ui.view.BaseView;
import es.amrp.garagelog.ui.view.DashboardView;
import es.amrp.garagelog.ui.view.GarageView;
import es.amrp.garagelog.ui.view.MaintenanceView;
import es.amrp.garagelog.ui.view.ModificationsView;
import es.amrp.garagelog.ui.view.StatsView;
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Window;
import javafx.util.Duration;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Monta la interfaz: barra lateral de navegación + zona central donde se cambian las pantallas.
 * Implementa {@link AppContext} para que las pantallas puedan comunicarse con ella.
 */
public class MainWindow implements AppContext {

    private final GarageService service;
    private final ExportService export;
    private final StackPane root = new StackPane();
    private final StackPane center = new StackPane();
    private final Map<Page, BaseView> views = new EnumMap<>(Page.class);
    private final Map<Page, ToggleButton> navButtons = new EnumMap<>(Page.class);
    private final ToggleGroup navGroup = new ToggleGroup();
    private final Label alertTitle = new Label();
    private final Label alertText = new Label();
    private final VBox alertBox = new VBox(4);
    private Page current;

    public MainWindow(GarageService service) {
        this.service = service;
        this.export = new ExportService(service);

        views.put(Page.DASHBOARD, new DashboardView(this));
        views.put(Page.GARAGE, new GarageView(this));
        views.put(Page.MODS, new ModificationsView(this));
        views.put(Page.MAINTENANCE, new MaintenanceView(this));
        views.put(Page.STATS, new StatsView(this));

        BorderPane layout = new BorderPane();
        layout.setLeft(sidebar());
        layout.setCenter(center);
        center.getStyleClass().add("content");
        root.getChildren().add(layout);
        root.getStyleClass().add("app-root");

        dataChanged();
        navigate(Page.DASHBOARD);
    }

    /** Nodo raíz para la Scene. */
    public StackPane root() {
        return root;
    }

    // ---------------------------------------------------------------- Sidebar

    private VBox sidebar() {
        // Logo "GARAGE//LOG"
        Text g = new Text("GARAGE");
        g.getStyleClass().add("logo-main");
        Text slash = new Text("//");
        slash.getStyleClass().add("logo-slash");
        Text l = new Text("LOG");
        l.getStyleClass().add("logo-accent");
        TextFlow logo = new TextFlow(g, slash, l);
        Label tagline = new Label("tuning · mantenimiento · gastos");
        tagline.getStyleClass().add("logo-tagline");
        VBox brand = new VBox(2, logo, tagline);
        brand.getStyleClass().add("brand");

        Label menu = new Label("MENÚ");
        menu.getStyleClass().add("nav-section");
        VBox nav = new VBox(4, menu);
        for (Page p : Page.values()) {
            ToggleButton b = new ToggleButton(p.label(), Icons.of(p.icon(), 18, "nav-icon"));
            b.getStyleClass().add("nav-button");
            b.setToggleGroup(navGroup);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setAlignment(Pos.CENTER_LEFT);
            b.setOnAction(e -> navigate(p));
            navButtons.put(p, b);
            nav.getChildren().add(b);
        }

        // Caja de avisos de mantenimiento (clic → pantalla de mantenimiento)
        alertTitle.getStyleClass().add("side-alert-title");
        alertText.getStyleClass().add("side-alert-text");
        alertText.setWrapText(true);
        Button go = new Button("Revisar →");
        go.getStyleClass().add("side-alert-link");
        go.setOnAction(e -> navigate(Page.MAINTENANCE));
        alertBox.getChildren().addAll(new HBox(8, Icons.of(Icons.WARNING, 16, "icon-amber"), alertTitle), alertText, go);
        alertBox.getStyleClass().add("side-alert");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label footer = new Label("v1.0  ·  Antonio M. Rodríguez");
        footer.getStyleClass().add("side-footer");

        VBox side = new VBox(22, brand, nav, spacer, alertBox, footer);
        side.getStyleClass().add("sidebar");
        side.setPrefWidth(250);
        side.setMinWidth(250);
        return side;
    }

    private void updateSidebarAlert() {
        List<MaintenanceAlert> pending = service.pendingAlerts();
        long overdue = pending.stream().filter(a -> a.level() == AlertLevel.OVERDUE).count();
        boolean show = !pending.isEmpty();
        alertBox.setVisible(show);
        alertBox.setManaged(show);
        if (show) {
            alertTitle.setText(pending.size() + (pending.size() == 1 ? " aviso" : " avisos"));
            alertText.setText(overdue > 0
                    ? overdue + " revisión vencida. " + pending.get(0).maintenance().type().label() + " del " + pending.get(0).car().model() + "."
                    : "Se acerca: " + pending.get(0).maintenance().type().label() + " del " + pending.get(0).car().model() + ".");
        }
    }

    // ------------------------------------------------------------- AppContext

    @Override
    public GarageService service() {
        return service;
    }

    @Override
    public ExportService export() {
        return export;
    }

    @Override
    public Window window() {
        return root.getScene() == null ? null : root.getScene().getWindow();
    }

    @Override
    public void navigate(Page page) {
        navButtons.get(page).setSelected(true);
        if (page == current) {
            return;
        }
        current = page;
        BaseView v = views.get(page);
        v.refresh();
        center.getChildren().setAll(v.root());
        // Pequeño fundido al cambiar de pantalla
        FadeTransition ft = new FadeTransition(Duration.millis(160), v.root());
        ft.setFromValue(0.3);
        ft.setToValue(1);
        ft.play();
    }

    @Override
    public void showModsOf(Car car) {
        navigate(Page.MODS);
        ((ModificationsView) views.get(Page.MODS)).filterByCar(car);
    }

    @Override
    public void dataChanged() {
        views.values().forEach(BaseView::refresh);
        updateSidebarAlert();
    }

    @Override
    public void toast(String message, boolean error) {
        Toast.show(root, message, error);
    }

    /** Pantalla visible ahora mismo (lo usa la herramienta de capturas). */
    public Page currentPage() {
        return current;
    }
}
