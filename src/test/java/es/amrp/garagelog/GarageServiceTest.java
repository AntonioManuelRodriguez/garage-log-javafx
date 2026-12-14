/**
 * Garage Log - Tests de la lógica de negocio.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog;

import es.amrp.garagelog.db.Database;
import es.amrp.garagelog.model.AlertLevel;
import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.Maintenance;
import es.amrp.garagelog.model.MaintenanceAlert;
import es.amrp.garagelog.model.MaintenanceType;
import es.amrp.garagelog.model.ModCategory;
import es.amrp.garagelog.model.ModStatus;
import es.amrp.garagelog.model.Modification;
import es.amrp.garagelog.service.DemoData;
import es.amrp.garagelog.service.ExportService;
import es.amrp.garagelog.service.GarageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba el servicio contra una base de datos SQLite en memoria,
 * con la fecha de "hoy" fijada para que los resultados no dependan del día.
 */
class GarageServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14);

    private Database db;
    private GarageService service;

    @BeforeEach
    void setUp() {
        db = Database.inMemory();
        service = new GarageService(db, () -> TODAY);
    }

    @AfterEach
    void tearDown() {
        db.close();
    }

    private Car newCar(int km) {
        return service.save(new Car(0, "Mercedes-Benz", "Clase B", "180 CDI", 2005, "2.0 CDI",
                109, km, "1234 BCD", "#30323c", ""));
    }

    // ------------------------------------------------------------------- CRUD

    @Test
    @DisplayName("Guardar un coche le asigna id y se puede leer")
    void saveAndReadCar() {
        Car c = newCar(200_000);
        assertTrue(c.id() > 0);
        assertEquals("Clase B", service.car(c.id()).orElseThrow().model());
        assertEquals(1, service.carCount());
    }

    @Test
    @DisplayName("Actualizar un coche cambia sus datos")
    void updateCar() {
        Car c = newCar(200_000);
        service.save(new Car(c.id(), c.brand(), c.model(), "200 CDI", c.year(), c.engine(), 140,
                c.mileage(), c.plate(), c.color(), "Cambiado"));
        Car read = service.car(c.id()).orElseThrow();
        assertEquals("200 CDI", read.version());
        assertEquals(140, read.horsepower());
    }

    @Test
    @DisplayName("Borrar un coche borra en cascada sus mods y mantenimientos")
    void deleteCascades() {
        Car c = newCar(200_000);
        service.save(new Modification(0, c.id(), "Escape", ModCategory.EXHAUST, "", 100, TODAY, ModStatus.INSTALLED, "", ""));
        service.save(new Maintenance(0, c.id(), MaintenanceType.OIL, TODAY, 200_000, 80, null, 0, ""));
        service.deleteCar(c.id());
        assertTrue(service.allMods().isEmpty());
        assertTrue(service.allMaintenance().isEmpty());
    }

    @Test
    @DisplayName("No deja guardar un coche sin marca o con año imposible")
    void validation() {
        assertThrows(IllegalArgumentException.class, () -> service.save(
                new Car(0, "", "X", "", 2000, "", 0, 0, "", "#fff", "")));
        assertThrows(IllegalArgumentException.class, () -> service.save(
                new Car(0, "Seat", "Ibiza", "", 1700, "", 0, 0, "", "#fff", "")));
        assertThrows(IllegalArgumentException.class, () -> service.save(
                new Modification(0, 1, "Pieza", ModCategory.OTHER, "", -5, TODAY, ModStatus.INSTALLED, "", "")));
    }

    // --------------------------------------------------------------- Gastos

    @Test
    @DisplayName("La wishlist no cuenta como dinero gastado")
    void wishlistNotSpent() {
        Car c = newCar(200_000);
        service.save(new Modification(0, c.id(), "Llantas", ModCategory.WHEELS, "", 500, TODAY, ModStatus.INSTALLED, "", ""));
        service.save(new Modification(0, c.id(), "Muelles", ModCategory.SUSPENSION, "", 200, TODAY, ModStatus.PURCHASED, "", ""));
        service.save(new Modification(0, c.id(), "Volante", ModCategory.INTERIOR, "", 300, null, ModStatus.WISHLIST, "", ""));
        service.save(new Maintenance(0, c.id(), MaintenanceType.OIL, TODAY, 200_000, 90, null, 0, ""));

        assertEquals(790, service.totalSpent(c.id()), 0.001);
        assertEquals(300, service.wishlistTotal(), 0.001);
        assertEquals(1, service.installedModsCount());
    }

    @Test
    @DisplayName("El gasto por mes devuelve todos los meses, aunque estén a cero")
    void spentByMonth() {
        Car c = newCar(200_000);
        service.save(new Modification(0, c.id(), "Escape", ModCategory.EXHAUST, "", 150, TODAY.minusMonths(2), ModStatus.INSTALLED, "", ""));
        service.save(new Maintenance(0, c.id(), MaintenanceType.ITV, TODAY, 200_000, 40, null, 0, ""));
        // Fuera del rango de 6 meses: no debe aparecer
        service.save(new Modification(0, c.id(), "Antiguo", ModCategory.OTHER, "", 999, TODAY.minusYears(2), ModStatus.INSTALLED, "", ""));

        Map<YearMonth, Double> m = service.spentByMonth(6);
        assertEquals(6, m.size());
        assertEquals(150, m.get(YearMonth.from(TODAY.minusMonths(2))), 0.001);
        assertEquals(40, m.get(YearMonth.from(TODAY)), 0.001);
        assertEquals(0, m.get(YearMonth.from(TODAY.minusMonths(1))), 0.001);
    }

    @Test
    @DisplayName("El gasto por categoría suma solo lo comprado o instalado")
    void spentByCategory() {
        Car c = newCar(200_000);
        service.save(new Modification(0, c.id(), "Radio", ModCategory.AUDIO, "", 200, TODAY, ModStatus.INSTALLED, "", ""));
        service.save(new Modification(0, c.id(), "Sub", ModCategory.AUDIO, "", 100, TODAY, ModStatus.PURCHASED, "", ""));
        service.save(new Modification(0, c.id(), "Altavoces", ModCategory.AUDIO, "", 999, null, ModStatus.WISHLIST, "", ""));
        assertEquals(300, service.spentByCategory().get(ModCategory.AUDIO), 0.001);
    }

    // -------------------------------------------------------------- Avisos

    @Test
    @DisplayName("Nivel de aviso: vencido, pronto y al día")
    void alertLevels() {
        Car c = newCar(100_000);
        // Vencido por fecha
        service.save(new Maintenance(0, c.id(), MaintenanceType.ITV, TODAY.minusYears(1), 90_000, 40, TODAY.minusDays(3), 0, ""));
        // Pronto por km (faltan 500)
        service.save(new Maintenance(0, c.id(), MaintenanceType.OIL, TODAY.minusMonths(2), 85_500, 80, TODAY.plusMonths(10), 100_500, ""));
        // Al día
        service.save(new Maintenance(0, c.id(), MaintenanceType.TYRES, TODAY.minusMonths(1), 99_000, 300, TODAY.plusYears(3), 140_000, ""));

        List<MaintenanceAlert> alerts = service.maintenanceAlerts();
        assertEquals(3, alerts.size());
        assertEquals(AlertLevel.OVERDUE, alerts.get(0).level());
        assertEquals(MaintenanceType.ITV, alerts.get(0).maintenance().type());
        assertEquals(AlertLevel.SOON, alerts.get(1).level());
        assertEquals(500, alerts.get(1).kmLeft());
        assertEquals(AlertLevel.OK, alerts.get(2).level());
        assertEquals(2, service.pendingAlerts().size());
    }

    @Test
    @DisplayName("Solo cuenta el último mantenimiento de cada tipo")
    void onlyLatestPerType() {
        Car c = newCar(100_000);
        service.save(new Maintenance(0, c.id(), MaintenanceType.OIL, TODAY.minusYears(2), 70_000, 80, TODAY.minusYears(1), 0, "viejo"));
        service.save(new Maintenance(0, c.id(), MaintenanceType.OIL, TODAY.minusMonths(1), 99_000, 80, TODAY.plusMonths(11), 114_000, "nuevo"));
        List<MaintenanceAlert> alerts = service.maintenanceAlerts();
        assertEquals(1, alerts.size());
        assertEquals("nuevo", alerts.get(0).maintenance().notes());
        assertEquals(AlertLevel.OK, alerts.get(0).level());
    }

    @Test
    @DisplayName("Un mantenimiento con más km actualiza el cuentakilómetros del coche")
    void maintenanceUpdatesMileage() {
        Car c = newCar(100_000);
        service.save(new Maintenance(0, c.id(), MaintenanceType.OIL, TODAY, 101_250, 80, null, 0, ""));
        assertEquals(101_250, service.car(c.id()).orElseThrow().mileage());
        // Con menos km no lo baja
        service.save(new Maintenance(0, c.id(), MaintenanceType.ITV, TODAY, 50_000, 40, null, 0, ""));
        assertEquals(101_250, service.car(c.id()).orElseThrow().mileage());
    }

    @Test
    @DisplayName("Las sugerencias de próxima revisión usan el intervalo del tipo")
    void suggestions() {
        assertEquals(TODAY.plusMonths(12), GarageService.suggestNextDate(MaintenanceType.OIL, TODAY));
        assertEquals(115_000, GarageService.suggestNextMileage(MaintenanceType.OIL, 100_000));
        assertEquals(0, GarageService.suggestNextMileage(MaintenanceType.ITV, 100_000));
        assertNull(GarageService.suggestNextDate(MaintenanceType.OIL, null));
    }

    // ---------------------------------------------------------- Demo y CSV

    @Test
    @DisplayName("Los datos de demo solo se cargan con el garaje vacío")
    void demoDataOnlyOnce() {
        DemoData.loadIfEmpty(service);
        int cars = service.carCount();
        int mods = service.allMods().size();
        assertTrue(cars >= 3);
        DemoData.loadIfEmpty(service);
        assertEquals(cars, service.carCount());
        assertEquals(mods, service.allMods().size());
        assertFalse(service.maintenanceAlerts().isEmpty());
    }

    @Test
    @DisplayName("La exportación CSV incluye cabecera, filas y total")
    void exportCsv(@TempDir Path tmp) throws Exception {
        Car c = newCar(200_000);
        service.save(new Modification(0, c.id(), "Escape; doble", ModCategory.EXHAUST, "Simons", 145.5, TODAY, ModStatus.INSTALLED, "", ""));
        service.save(new Maintenance(0, c.id(), MaintenanceType.OIL, TODAY, 200_000, 89, null, 0, "5W-30"));

        Path f = tmp.resolve(ExportService.suggestedFileName(c));
        int rows = new ExportService(service).exportCarHistory(c, f);
        assertEquals(2, rows);
        assertEquals("garage-log_mercedes-benz-clase-b.csv", f.getFileName().toString());

        String csv = Files.readString(f, StandardCharsets.UTF_8);
        assertTrue(csv.contains("Tipo;Fecha;Concepto"));
        assertTrue(csv.contains("\"Escape; doble (Simons)\""), "Los campos con ; van entre comillas");
        assertTrue(csv.contains("TOTAL;234,50"));
    }
}
