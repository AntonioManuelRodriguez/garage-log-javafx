/**
 * Garage Log - Acceso a datos de los coches.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.dao;

import es.amrp.garagelog.db.DataAccessException;
import es.amrp.garagelog.db.Database;
import es.amrp.garagelog.model.Car;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CRUD de la tabla {@code cars}.
 */
public class CarDao {

    private final Connection cn;

    public CarDao(Database db) {
        this.cn = db.connection();
    }

    /** Todos los coches ordenados por marca y modelo. */
    public List<Car> findAll() {
        List<Car> cars = new ArrayList<>();
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM cars ORDER BY brand, model")) {
            while (rs.next()) {
                cars.add(map(rs));
            }
            return cars;
        } catch (SQLException e) {
            throw new DataAccessException("Error al leer los coches", e);
        }
    }

    /** Busca un coche por id. */
    public Optional<Car> findById(int id) {
        try (PreparedStatement ps = cn.prepareStatement("SELECT * FROM cars WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar el coche " + id, e);
        }
    }

    /** Inserta un coche y lo devuelve con el id generado. */
    public Car insert(Car c) {
        String sql = """
                INSERT INTO cars (brand, model, version, year, engine, horsepower, mileage, plate, color, notes)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            fill(ps, c);
            ps.executeUpdate();
            return c.withId(Database.lastInsertId(cn));
        } catch (SQLException e) {
            throw new DataAccessException("Error al guardar el coche", e);
        }
    }

    /** Actualiza todos los campos de un coche existente. */
    public void update(Car c) {
        String sql = """
                UPDATE cars SET brand=?, model=?, version=?, year=?, engine=?, horsepower=?,
                                mileage=?, plate=?, color=?, notes=?
                WHERE id=?""";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            fill(ps, c);
            ps.setInt(11, c.id());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar el coche", e);
        }
    }

    /** Borra un coche (y por CASCADE sus mods y mantenimientos). */
    public void delete(int id) {
        try (PreparedStatement ps = cn.prepareStatement("DELETE FROM cars WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al borrar el coche", e);
        }
    }

    /** Número de coches guardados. */
    public int count() {
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM cars")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Error al contar los coches", e);
        }
    }

    // Rellena los 10 primeros parámetros del INSERT/UPDATE
    private static void fill(PreparedStatement ps, Car c) throws SQLException {
        ps.setString(1, c.brand());
        ps.setString(2, c.model());
        ps.setString(3, c.version());
        ps.setInt(4, c.year());
        ps.setString(5, c.engine());
        ps.setInt(6, c.horsepower());
        ps.setInt(7, c.mileage());
        ps.setString(8, c.plate());
        ps.setString(9, c.color());
        ps.setString(10, c.notes());
    }

    // Convierte una fila del ResultSet en un Car
    private static Car map(ResultSet rs) throws SQLException {
        return new Car(
                rs.getInt("id"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getString("version"),
                rs.getInt("year"),
                rs.getString("engine"),
                rs.getInt("horsepower"),
                rs.getInt("mileage"),
                rs.getString("plate"),
                rs.getString("color"),
                rs.getString("notes"));
    }
}
