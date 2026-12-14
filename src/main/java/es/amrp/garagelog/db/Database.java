/**
 * Garage Log - Conexión y esquema de la base de datos SQLite.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestiona una única conexión a SQLite y crea las tablas si no existen.
 * <p>
 * Por defecto la base de datos se guarda en {@code ~/.garagelog/garage.db},
 * así no hace falta instalar ni configurar ningún servidor.
 */
public final class Database implements AutoCloseable {

    private final Connection connection;

    /**
     * Abre (o crea) la base de datos en la URL JDBC indicada.
     *
     * @param jdbcUrl por ejemplo {@code jdbc:sqlite:/ruta/garage.db} o {@code jdbc:sqlite::memory:}
     */
    public Database(String jdbcUrl) {
        try {
            connection = DriverManager.getConnection(jdbcUrl);
            try (Statement st = connection.createStatement()) {
                // SQLite no activa las claves foráneas por defecto
                st.execute("PRAGMA foreign_keys = ON");
            }
            createSchema();
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo abrir la base de datos: " + jdbcUrl, e);
        }
    }

    /** Abre la base de datos en la carpeta del usuario. */
    public static Database openDefault() {
        try {
            Path dir = Path.of(System.getProperty("user.home"), ".garagelog");
            Files.createDirectories(dir);
            return new Database("jdbc:sqlite:" + dir.resolve("garage.db"));
        } catch (java.io.IOException e) {
            throw new DataAccessException("No se pudo crear la carpeta de datos", e);
        }
    }

    /** Base de datos en memoria (para tests y capturas). */
    public static Database inMemory() {
        return new Database("jdbc:sqlite::memory:");
    }

    /** Conexión compartida por los DAO. */
    public Connection connection() {
        return connection;
    }

    /**
     * Id generado por el último INSERT en esta conexión.
     * Se usa en vez de getGeneratedKeys(), que las versiones nuevas del driver de SQLite ya no soportan.
     */
    public static int lastInsertId(Connection cn) throws SQLException {
        try (Statement st = cn.createStatement();
             java.sql.ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Crea las tablas. Al borrar un coche se borran también sus mods y mantenimientos (CASCADE). */
    private void createSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS cars (
                        id          INTEGER PRIMARY KEY AUTOINCREMENT,
                        brand       TEXT    NOT NULL,
                        model       TEXT    NOT NULL,
                        version     TEXT,
                        year        INTEGER NOT NULL,
                        engine      TEXT,
                        horsepower  INTEGER NOT NULL DEFAULT 0,
                        mileage     INTEGER NOT NULL DEFAULT 0,
                        plate       TEXT,
                        color       TEXT    NOT NULL DEFAULT '#ff2e88',
                        notes       TEXT
                    )""");
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS modifications (
                        id        INTEGER PRIMARY KEY AUTOINCREMENT,
                        car_id    INTEGER NOT NULL REFERENCES cars(id) ON DELETE CASCADE,
                        name      TEXT    NOT NULL,
                        category  TEXT    NOT NULL,
                        brand     TEXT,
                        cost      REAL    NOT NULL DEFAULT 0,
                        date      TEXT,
                        status    TEXT    NOT NULL,
                        workshop  TEXT,
                        notes     TEXT
                    )""");
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS maintenance (
                        id            INTEGER PRIMARY KEY AUTOINCREMENT,
                        car_id        INTEGER NOT NULL REFERENCES cars(id) ON DELETE CASCADE,
                        type          TEXT    NOT NULL,
                        date          TEXT    NOT NULL,
                        mileage       INTEGER NOT NULL DEFAULT 0,
                        cost          REAL    NOT NULL DEFAULT 0,
                        next_date     TEXT,
                        next_mileage  INTEGER NOT NULL DEFAULT 0,
                        notes         TEXT
                    )""");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_mods_car ON modifications(car_id)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_maint_car ON maintenance(car_id)");
        }
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException ignored) {
            // Al cerrar la app no hay nada más que hacer
        }
    }
}
