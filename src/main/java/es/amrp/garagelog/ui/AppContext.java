/**
 * Garage Log - Contexto compartido por las pantallas.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui;

import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.service.ExportService;
import es.amrp.garagelog.service.GarageService;
import javafx.stage.Window;

/**
 * Lo que cada pantalla necesita de la ventana principal:
 * los servicios, navegar a otra sección, avisar de cambios y mostrar notificaciones.
 */
public interface AppContext {

    GarageService service();

    ExportService export();

    Window window();

    /** Cambia de sección. */
    void navigate(Page page);

    /** Va a Modificaciones filtrando por un coche. */
    void showModsOf(Car car);

    /** Avisa de que los datos han cambiado para que todas las pantallas se refresquen. */
    void dataChanged();

    /** Notificación flotante. */
    void toast(String message, boolean error);
}
