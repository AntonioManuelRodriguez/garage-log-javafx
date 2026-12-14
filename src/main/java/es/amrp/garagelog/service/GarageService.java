/**
 * Garage Log - Lógica de negocio del garaje.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.service;

import es.amrp.garagelog.dao.CarDao;
import es.amrp.garagelog.dao.MaintenanceDao;
import es.amrp.garagelog.dao.ModificationDao;
import es.amrp.garagelog.db.Database;
import es.amrp.garagelog.model.AlertLevel;
import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.Maintenance;
import es.amrp.garagelog.model.MaintenanceAlert;
import es.amrp.garagelog.model.MaintenanceType;
import es.amrp.garagelog.model.ModCategory;
import es.amrp.garagelog.model.ModStatus;
import es.amrp.garagelog.model.Modification;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Punto único de acceso para la interfaz: CRUD, estadísticas y avisos.
 * La interfaz nunca habla directamente con los DAO.
 */
public class GarageService {

    /** Días antes de la fecha a partir de los que un mantenimiento sale como "pronto". */
    public static final int SOON_DAYS = 30;
    /** Km antes de la revisión a partir de los que sale como "pronto". */
    public static final int SOON_KM = 1_000;

    private final CarDao cars;
    private final ModificationDao mods;
    private final MaintenanceDao maintenance;
    private final Supplier<LocalDate> today;

    /** Constructor normal: usa la fecha real del sistema. */
    public GarageService(Database db) {
        this(db, LocalDate::now);
    }

    /** Constructor que permite fijar "hoy" (útil para los tests). */
    public GarageService(Database db, Supplier<LocalDate> today) {
        this.cars = new CarDao(db);
        this.mods = new ModificationDao(db);
        this.maintenance = new MaintenanceDao(db);
        this.today = today;
    }

    /** Fecha que la app considera "hoy". */
    public LocalDate today() {
        return today.get();
    }

    // ------------------------------------------------------------------ Coches

    public List<Car> allCars() {
        return cars.findAll();
    }

    public Optional<Car> car(int id) {
        return cars.findById(id);
    }

    /** Guarda el coche: si no tiene id lo inserta, si lo tiene lo actualiza. */
    public Car save(Car c) {
        validate(c);
        if (c.id() == 0) {
            return cars.insert(c);
        }
        cars.update(c);
        return c;
    }

    public void deleteCar(int id) {
        cars.delete(id);
    }

    public int carCount() {
        return cars.count();
    }

    // ---------------------------------------------------------- Modificaciones

    public List<Modification> allMods() {
        return mods.findAll();
    }

    public List<Modification> modsOf(int carId) {
        return mods.findByCar(carId);
    }

    public Modification save(Modification m) {
        if (m.name() == null || m.name().isBlank()) {
            throw new IllegalArgumentException("La modificación necesita un nombre");
        }
        if (m.cost() < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        if (m.id() == 0) {
            return mods.insert(m);
        }
        mods.update(m);
        return m;
    }

    public void deleteMod(int id) {
        mods.delete(id);
    }

    // ----------------------------------------------------------- Mantenimiento

    public List<Maintenance> allMaintenance() {
        return maintenance.findAll();
    }

    public List<Maintenance> maintenanceOf(int carId) {
        return maintenance.findByCar(carId);
    }

    /**
     * Guarda un mantenimiento. Si el km del mantenimiento es mayor que el del coche,
     * actualiza también los km del coche (así el cuentakilómetros nunca va hacia atrás).
     */
    public Maintenance save(Maintenance m) {
        if (m.date() == null) {
            throw new IllegalArgumentException("El mantenimiento necesita una fecha");
        }
        Maintenance saved;
        if (m.id() == 0) {
            saved = maintenance.insert(m);
        } else {
            maintenance.update(m);
            saved = m;
        }
        cars.findById(m.carId())
                .filter(c -> m.mileage() > c.mileage())
                .ifPresent(c -> cars.update(new Car(c.id(), c.brand(), c.model(), c.version(), c.year(),
                        c.engine(), c.horsepower(), m.mileage(), c.plate(), c.color(), c.notes())));
        return saved;
    }

    public void deleteMaintenance(int id) {
        maintenance.delete(id);
    }

    /** Propone la próxima fecha según el intervalo típico del tipo. */
    public static LocalDate suggestNextDate(MaintenanceType type, LocalDate from) {
        return type.monthsInterval() == 0 || from == null ? null : from.plusMonths(type.monthsInterval());
    }

    /** Propone los próximos km según el intervalo típico del tipo. */
    public static int suggestNextMileage(MaintenanceType type, int fromKm) {
        return type.kmInterval() == 0 ? 0 : fromKm + type.kmInterval();
    }

    // ------------------------------------------------------------- Estadísticas

    /** Dinero gastado en un coche: mods compradas o instaladas + mantenimientos. */
    public double totalSpent(int carId) {
        double modsTotal = modsOf(carId).stream().filter(Modification::isSpent).mapToDouble(Modification::cost).sum();
        double maintTotal = maintenanceOf(carId).stream().mapToDouble(Maintenance::cost).sum();
        return modsTotal + maintTotal;
    }

    /** Dinero gastado en todo el garaje. */
    public double totalSpent() {
        double modsTotal = allMods().stream().filter(Modification::isSpent).mapToDouble(Modification::cost).sum();
        double maintTotal = allMaintenance().stream().mapToDouble(Maintenance::cost).sum();
        return modsTotal + maintTotal;
    }

    /** Lo que costaría la wishlist entera. */
    public double wishlistTotal() {
        return allMods().stream()
                .filter(m -> m.status() == ModStatus.WISHLIST)
                .mapToDouble(Modification::cost).sum();
    }

    /** Número de modificaciones ya montadas. */
    public long installedModsCount() {
        return allMods().stream().filter(m -> m.status() == ModStatus.INSTALLED).count();
    }

    /** Gasto en mods agrupado por categoría (solo categorías con gasto). */
    public Map<ModCategory, Double> spentByCategory() {
        Map<ModCategory, Double> map = new EnumMap<>(ModCategory.class);
        for (Modification m : allMods()) {
            if (m.isSpent()) {
                map.merge(m.category(), m.cost(), Double::sum);
            }
        }
        return map;
    }

    /**
     * Gasto total (mods + mantenimiento) de los últimos {@code months} meses, incluido el actual.
     * Devuelve todos los meses aunque estén a cero, en orden cronológico.
     */
    public Map<YearMonth, Double> spentByMonth(int months) {
        YearMonth current = YearMonth.from(today());
        Map<YearMonth, Double> map = new LinkedHashMap<>();
        for (int i = months - 1; i >= 0; i--) {
            map.put(current.minusMonths(i), 0.0);
        }
        for (Modification m : allMods()) {
            if (m.isSpent() && m.date() != null) {
                map.computeIfPresent(YearMonth.from(m.date()), (k, v) -> v + m.cost());
            }
        }
        for (Maintenance m : allMaintenance()) {
            map.computeIfPresent(YearMonth.from(m.date()), (k, v) -> v + m.cost());
        }
        return map;
    }

    /** Gasto total por coche (nombre visible → euros), de más a menos. */
    public Map<String, Double> spentByCar() {
        return allCars().stream()
                .sorted(Comparator.comparingDouble((Car c) -> totalSpent(c.id())).reversed())
                .collect(Collectors.toMap(Car::displayName, c -> totalSpent(c.id()),
                        Double::sum, LinkedHashMap::new));
    }

    // ------------------------------------------------------------------- Avisos

    /**
     * Calcula los avisos de mantenimiento: para cada coche y tipo coge el último registro
     * y compara su próxima fecha / próximos km con hoy y con los km actuales del coche.
     * Devuelve primero los vencidos, luego los próximos y luego los que están al día.
     */
    public List<MaintenanceAlert> maintenanceAlerts() {
        List<MaintenanceAlert> alerts = new ArrayList<>();
        LocalDate now = today();
        for (Car car : allCars()) {
            // Último registro de cada tipo (la lista viene ordenada de más nuevo a más viejo)
            Map<MaintenanceType, Maintenance> latest = new EnumMap<>(MaintenanceType.class);
            for (Maintenance m : maintenanceOf(car.id())) {
                latest.putIfAbsent(m.type(), m);
            }
            for (Maintenance m : latest.values()) {
                if (m.nextDate() == null && m.nextMileage() == 0) {
                    continue; // No tiene próxima revisión, no hay nada que avisar
                }
                long days = m.nextDate() == null ? Integer.MAX_VALUE : ChronoUnit.DAYS.between(now, m.nextDate());
                int km = m.nextMileage() == 0 ? Integer.MAX_VALUE : m.nextMileage() - car.mileage();
                alerts.add(new MaintenanceAlert(car, m, levelFor(days, km), days, km));
            }
        }
        alerts.sort(Comparator.comparing(MaintenanceAlert::level)
                .thenComparingLong(a -> Math.min(a.daysLeft(), a.kmLeft() / 50L)));
        return alerts;
    }

    /** Avisos que requieren atención (vencidos o próximos). */
    public List<MaintenanceAlert> pendingAlerts() {
        return maintenanceAlerts().stream().filter(a -> a.level() != AlertLevel.OK).toList();
    }

    /** Decide el nivel de aviso a partir de los días y km que faltan. */
    static AlertLevel levelFor(long daysLeft, int kmLeft) {
        if (daysLeft < 0 || kmLeft < 0) {
            return AlertLevel.OVERDUE;
        }
        if (daysLeft <= SOON_DAYS || kmLeft <= SOON_KM) {
            return AlertLevel.SOON;
        }
        return AlertLevel.OK;
    }

    // ---------------------------------------------------------------- Validación

    private static void validate(Car c) {
        if (c.brand() == null || c.brand().isBlank() || c.model() == null || c.model().isBlank()) {
            throw new IllegalArgumentException("La marca y el modelo son obligatorios");
        }
        int maxYear = LocalDate.now().getYear() + 1;
        if (c.year() < 1886 || c.year() > maxYear) {
            throw new IllegalArgumentException("El año tiene que estar entre 1886 y " + maxYear);
        }
        if (c.mileage() < 0 || c.horsepower() < 0) {
            throw new IllegalArgumentException("Los km y los CV no pueden ser negativos");
        }
    }
}
