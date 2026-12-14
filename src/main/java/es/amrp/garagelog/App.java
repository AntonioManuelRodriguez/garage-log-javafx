/**
 * Garage Log - Clase principal de JavaFX.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog;

import es.amrp.garagelog.db.Database;
import es.amrp.garagelog.service.DemoData;
import es.amrp.garagelog.service.GarageService;
import es.amrp.garagelog.ui.MainWindow;
import es.amrp.garagelog.ui.Theme;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Arranca la app: abre la base de datos, carga los datos de ejemplo la primera vez
 * y muestra la ventana principal.
 */
public class App extends Application {

    private Database db;

    @Override
    public void start(Stage stage) {
        db = Database.openDefault();
        GarageService service = new GarageService(db);
        DemoData.loadIfEmpty(service);

        MainWindow window = new MainWindow(service);
        Scene scene = new Scene(window.root(), 1440, 900);
        scene.getStylesheets().add(Theme.CSS);

        stage.setTitle("Garage Log");
        stage.getIcons().add(new Image(App.class.getResourceAsStream("/es/amrp/garagelog/icon.png")));
        stage.setMinWidth(1200);
        stage.setMinHeight(760);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (db != null) {
            db.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
