/**
 * Garage Log - Lanzador para el .jar ejecutable.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog;

/**
 * Clase main que NO extiende de Application.
 * Hace falta para que el .jar con todas las dependencias arranque sin
 * el error "JavaFX runtime components are missing".
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
