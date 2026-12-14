/**
 * Garage Log - Modelo de un coche del garaje.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.model;

/**
 * Representa un coche guardado en el garaje.
 *
 * @param id         identificador en la base de datos (0 si todavía no está guardado)
 * @param brand      marca (Mercedes-Benz, Toyota...)
 * @param model      modelo (Clase B, Supra...)
 * @param version    versión o acabado (180 CDI, RZ...)
 * @param year       año de fabricación
 * @param engine     motor (2.0 CDI, 2JZ-GTE...)
 * @param horsepower potencia en CV
 * @param mileage    kilómetros actuales
 * @param plate      matrícula
 * @param color      color en formato hexadecimal (#RRGGBB) para pintar la silueta
 * @param notes      notas libres
 */
public record Car(
        int id,
        String brand,
        String model,
        String version,
        int year,
        String engine,
        int horsepower,
        int mileage,
        String plate,
        String color,
        String notes) {

    /** Devuelve una copia del coche con otro id (se usa al insertarlo en la BD). */
    public Car withId(int newId) {
        return new Car(newId, brand, model, version, year, engine, horsepower, mileage, plate, color, notes);
    }

    /** Nombre corto para mostrar en listas: "Mercedes-Benz Clase B". */
    public String displayName() {
        return brand + " " + model;
    }

    /** Nombre completo con versión: "Mercedes-Benz Clase B 180 CDI". */
    public String fullName() {
        return version == null || version.isBlank() ? displayName() : displayName() + " " + version;
    }

    @Override
    public String toString() {
        // Lo usan los ComboBox para mostrar el coche
        return fullName();
    }
}
