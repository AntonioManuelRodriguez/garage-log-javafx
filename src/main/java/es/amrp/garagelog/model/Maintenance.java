/**
 * Garage Log - Modelo de un registro de mantenimiento.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.model;

import java.time.LocalDate;

/**
 * Un mantenimiento hecho a un coche, con la próxima revisión prevista.
 *
 * @param id          identificador en la base de datos
 * @param carId       coche al que pertenece
 * @param type        tipo de mantenimiento
 * @param date        fecha en que se hizo
 * @param mileage     km del coche cuando se hizo
 * @param cost        precio en euros
 * @param nextDate    fecha de la próxima revisión (puede ser null)
 * @param nextMileage km de la próxima revisión (0 si no aplica)
 * @param notes       notas libres
 */
public record Maintenance(
        int id,
        int carId,
        MaintenanceType type,
        LocalDate date,
        int mileage,
        double cost,
        LocalDate nextDate,
        int nextMileage,
        String notes) {

    /** Devuelve una copia con otro id. */
    public Maintenance withId(int newId) {
        return new Maintenance(newId, carId, type, date, mileage, cost, nextDate, nextMileage, notes);
    }
}
