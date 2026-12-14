/**
 * Garage Log - Herramienta para generar las capturas del README.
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
import es.amrp.garagelog.ui.Page;
import es.amrp.garagelog.ui.Theme;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Abre la app con los datos de demo en una base de datos en memoria,
 * recorre las pantallas y guarda una captura PNG de cada una en docs/screenshots.
 * <p>
 * Uso: {@code mvn test-compile exec:java -Dexec.mainClass=es.amrp.garagelog.ScreenshotTool -Dexec.classpathScope=test}
 */
public class ScreenshotTool extends Application {

    private static Path outDir = Path.of("docs", "screenshots");

    public static void main(String[] args) {
        if (args.length > 0) {
            outDir = Path.of(args[0]);
        }
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        Files.createDirectories(outDir);
        Database db = Database.inMemory();
        GarageService service = new GarageService(db);
        DemoData.loadIfEmpty(service);

        MainWindow window = new MainWindow(service);
        Scene scene = new Scene(window.root(), 1440, 900);
        scene.getStylesheets().add(Theme.CSS);
        stage.setScene(scene);
        stage.show();

        // Cada captura en un hilo aparte que espera a que JavaFX pinte la pantalla
        new Thread(() -> {
            try {
                shoot(window, scene, Page.DASHBOARD, "01-dashboard.png", null);
                shoot(window, scene, Page.GARAGE, "02-garage.png", null);
                shoot(window, scene, Page.MODS, "03-mods.png", null);
                shoot(window, scene, Page.MAINTENANCE, "04-maintenance.png", null);
                shoot(window, scene, Page.STATS, "05-stats.png", null);
                // Modificaciones filtradas por el Supra
                shoot(window, scene, Page.MODS, "06-mods-supra.png",
                        () -> window.showModsOf(service.allCars().stream()
                                .filter(c -> c.model().equals("Supra")).findFirst().orElseThrow()));
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                db.close();
                Platform.exit();
            }
        }).start();
    }

    private static void shoot(MainWindow w, Scene scene, Page page, String file, Runnable extra) throws Exception {
        Platform.runLater(() -> {
            w.navigate(page);
            if (extra != null) {
                extra.run();
            }
        });
        Thread.sleep(900); // Deja terminar el fundido y el layout
        final WritableImage[] img = new WritableImage[1];
        Object lock = new Object();
        Platform.runLater(() -> {
            img[0] = scene.getRoot().snapshot(new SnapshotParameters(), null);
            synchronized (lock) {
                lock.notifyAll();
            }
        });
        synchronized (lock) {
            while (img[0] == null) {
                lock.wait(200);
            }
        }
        ImageIO.write(toBuffered(img[0]), "png", new File(outDir.toFile(), file));
        System.out.println("Captura: " + file);
    }

    // Convierte la imagen de JavaFX a BufferedImage sin depender de javafx-swing
    private static BufferedImage toBuffered(WritableImage fx) {
        int wPx = (int) fx.getWidth();
        int hPx = (int) fx.getHeight();
        BufferedImage out = new BufferedImage(wPx, hPx, BufferedImage.TYPE_INT_RGB);
        PixelReader pr = fx.getPixelReader();
        for (int y = 0; y < hPx; y++) {
            for (int x = 0; x < wPx; x++) {
                out.setRGB(x, y, pr.getArgb(x, y));
            }
        }
        return out;
    }
}
