/**
 * Garage Log - Excepción de acceso a datos.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.db;

/**
 * Envuelve las SQLException para no obligar a capturarlas en toda la interfaz.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
