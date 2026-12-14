/**
 * Garage Log - Acceso a datos de las modificaciones.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.dao;

import es.amrp.garagelog.db.DataAccessException;
import es.amrp.garagelog.db.Database;
import es.amrp.garagelog.model.ModCategory;
import es.amrp.garagelog.model.ModStatus;
import es.amrp.garagelog.model.Modification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de la tabla {@code modifications}.
 * Las fechas se guardan como texto ISO (2026-12-14), que SQLite ordena bien.
 */
public class ModificationDao {

    private final Connection cn;

    public ModificationDao(Database db) {
        this.cn = db.connection();
    }

    /** Todas las modificaciones, de la más reciente a la más antigua. */
    public List<Modification> findAll() {
        return query("SELECT * FROM modifications ORDER BY date DESC, id DESC", null);
    }

    /** Modificaciones de un coche concreto. */
    public List<Modification> findByCar(int carId) {
        return query("SELECT * FROM modifications WHERE car_id = ? ORDER BY date DESC, id DESC", carId);
    }

    /** Inserta y devuelve la modificación con su id. */
    public Modification insert(Modification m) {
        String sql = """
                INSERT INTO modifications (car_id, name, category, brand, cost, date, status, workshop, notes)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            fill(ps, m);
            ps.executeUpdate();
            return m.withId(Database.lastInsertId(cn));
        } catch (SQLException e) {
            throw new DataAccessException("Error al guardar la modificación", e);
        }
    }

    /** Actualiza una modificación existente. */
    public void update(Modification m) {
        String sql = """
                UPDATE modifications SET car_id=?, name=?, category=?, brand=?, cost=?, date=?,
                                         status=?, workshop=?, notes=?
                WHERE id=?""";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            fill(ps, m);
            ps.setInt(10, m.id());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar la modificación", e);
        }
    }

    /** Borra una modificación. */
    public void delete(int id) {
        try (PreparedStatement ps = cn.prepareStatement("DELETE FROM modifications WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al borrar la modificación", e);
        }
    }

    // Ejecuta una consulta con un parámetro opcional (el id del coche)
    private List<Modification> query(String sql, Integer carId) {
        List<Modification> list = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            if (carId != null) {
                ps.setInt(1, carId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Error al leer las modificaciones", e);
        }
    }

    private static void fill(PreparedStatement ps, Modification m) throws SQLException {
        ps.setInt(1, m.carId());
        ps.setString(2, m.name());
        ps.setString(3, m.category().name());
        ps.setString(4, m.brand());
        ps.setDouble(5, m.cost());
        ps.setString(6, m.date() == null ? null : m.date().toString());
        ps.setString(7, m.status().name());
        ps.setString(8, m.workshop());
        ps.setString(9, m.notes());
    }

    private static Modification map(ResultSet rs) throws SQLException {
        String date = rs.getString("date");
        return new Modification(
                rs.getInt("id"),
                rs.getInt("car_id"),
                rs.getString("name"),
                ModCategory.valueOf(rs.getString("category")),
                rs.getString("brand"),
                rs.getDouble("cost"),
                date == null ? null : LocalDate.parse(date),
                ModStatus.valueOf(rs.getString("status")),
                rs.getString("workshop"),
                rs.getString("notes"));
    }
}
