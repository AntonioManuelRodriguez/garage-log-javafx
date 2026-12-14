/**
 * Garage Log - Modelo de una modificación.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.model;

import java.time.LocalDate;

/**
 * Una modificación (tuning) hecha o planeada para un coche.
 *
 * @param id       identificador en la base de datos
 * @param carId    coche al que pertenece
 * @param name     nombre de la pieza o trabajo ("Escape inox doble salida")
 * @param category categoría (motor, audio, escape...)
 * @param brand    marca de la pieza
 * @param cost     precio en euros
 * @param date     fecha de compra o montaje
 * @param status   estado (wishlist, comprada, instalada)
 * @param workshop taller donde se montó (vacío si fue en casa)
 * @param notes    notas libres
 */
public record Modification(
        int id,
        int carId,
        String name,
        ModCategory category,
        String brand,
        double cost,
        LocalDate date,
        ModStatus status,
        String workshop,
        String notes) {

    /** Devuelve una copia con otro id. */
    public Modification withId(int newId) {
        return new Modification(newId, carId, name, category, brand, cost, date, status, workshop, notes);
    }

    /** Solo cuenta como dinero gastado si ya se ha comprado o montado. */
    public boolean isSpent() {
        return status != ModStatus.WISHLIST;
    }
}
