/**
 * Garage Log - Acceso a datos de los mantenimientos.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.dao;

import es.amrp.garagelog.db.DataAccessException;
import es.amrp.garagelog.db.Database;
import es.amrp.garagelog.model.Maintenance;
import es.amrp.garagelog.model.MaintenanceType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de la tabla {@code maintenance}.
 */
public class MaintenanceDao {

    private final Connection cn;

    public MaintenanceDao(Database db) {
        this.cn = db.connection();
    }

    /** Todos los mantenimientos, del más reciente al más antiguo. */
    public List<Maintenance> findAll() {
        return query("SELECT * FROM maintenance ORDER BY date DESC, id DESC", null);
    }

    /** Mantenimientos de un coche. */
    public List<Maintenance> findByCar(int carId) {
        return query("SELECT * FROM maintenance WHERE car_id = ? ORDER BY date DESC, id DESC", carId);
    }

    /** Inserta y devuelve el registro con su id. */
    public Maintenance insert(Maintenance m) {
        String sql = """
                INSERT INTO maintenance (car_id, type, date, mileage, cost, next_date, next_mileage, notes)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            fill(ps, m);
            ps.executeUpdate();
            return m.withId(Database.lastInsertId(cn));
        } catch (SQLException e) {
            throw new DataAccessException("Error al guardar el mantenimiento", e);
        }
    }

    /** Actualiza un registro existente. */
    public void update(Maintenance m) {
        String sql = """
                UPDATE maintenance SET car_id=?, type=?, date=?, mileage=?, cost=?,
                                       next_date=?, next_mileage=?, notes=?
                WHERE id=?""";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            fill(ps, m);
            ps.setInt(9, m.id());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar el mantenimiento", e);
        }
    }

    /** Borra un registro. */
    public void delete(int id) {
        try (PreparedStatement ps = cn.prepareStatement("DELETE FROM maintenance WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al borrar el mantenimiento", e);
        }
    }

    private List<Maintenance> query(String sql, Integer carId) {
        List<Maintenance> list = new ArrayList<>();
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
            throw new DataAccessException("Error al leer los mantenimientos", e);
        }
    }

    private static void fill(PreparedStatement ps, Maintenance m) throws SQLException {
        ps.setInt(1, m.carId());
        ps.setString(2, m.type().name());
        ps.setString(3, m.date().toString());
        ps.setInt(4, m.mileage());
        ps.setDouble(5, m.cost());
        ps.setString(6, m.nextDate() == null ? null : m.nextDate().toString());
        ps.setInt(7, m.nextMileage());
        ps.setString(8, m.notes());
    }

    private static Maintenance map(ResultSet rs) throws SQLException {
        String next = rs.getString("next_date");
        return new Maintenance(
                rs.getInt("id"),
                rs.getInt("car_id"),
                MaintenanceType.valueOf(rs.getString("type")),
                LocalDate.parse(rs.getString("date")),
                rs.getInt("mileage"),
                rs.getDouble("cost"),
                next == null ? null : LocalDate.parse(next),
                rs.getInt("next_mileage"),
                rs.getString("notes"));
    }
}
