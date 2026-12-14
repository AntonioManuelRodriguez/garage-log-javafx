/**
 * Garage Log - Datos de ejemplo para la primera vez que se abre la app.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.service;

import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.Maintenance;
import es.amrp.garagelog.model.MaintenanceType;
import es.amrp.garagelog.model.ModCategory;
import es.amrp.garagelog.model.ModStatus;
import es.amrp.garagelog.model.Modification;

import java.time.LocalDate;

/**
 * Rellena el garaje con unos coches de ejemplo para que la app no arranque vacía.
 * Las fechas son relativas a "hoy" para que los avisos y las gráficas siempre tengan sentido.
 */
public final class DemoData {

    private DemoData() {
    }

    /** Carga los datos de ejemplo solo si no hay ningún coche. */
    public static void loadIfEmpty(GarageService s) {
        if (s.carCount() > 0) {
            return;
        }
        LocalDate t = s.today();

        // ---------------------------------------------------- Mercedes Clase B
        Car merc = s.save(new Car(0, "Mercedes-Benz", "Clase B", "180 CDI (W245)", 2005, "2.0 CDI OM640",
                109, 248_500, "1234 BCD", "#30323c", "Mi coche de diario y el proyecto principal."));
        mod(s, merc, "Reprogramación Stage 1", ModCategory.ENGINE, "Tuning Box", 320, t.minusMonths(10), ModStatus.INSTALLED, "Taller Huelva Performance", "+25 CV y +60 Nm");
        mod(s, merc, "Colas de escape inox doble salida", ModCategory.EXHAUST, "Simons", 145, t.minusMonths(8), ModStatus.INSTALLED, "", "Montadas en casa");
        mod(s, merc, "Radio Android 9\" CarPlay", ModCategory.AUDIO, "Atoto", 210, t.minusMonths(7), ModStatus.INSTALLED, "", "");
        mod(s, merc, "Subwoofer + etapa 2 canales", ModCategory.AUDIO, "Pioneer", 260, t.minusMonths(5), ModStatus.INSTALLED, "Car Audio Sevilla", "");
        mod(s, merc, "Llantas 18\" AMG réplica", ModCategory.WHEELS, "AMG Style", 540, t.minusMonths(3), ModStatus.INSTALLED, "Neumáticos Rocío", "225/40 R18");
        mod(s, merc, "Kit LED interior y cruces", ModCategory.LIGHTING, "Osram", 65, t.minusMonths(2), ModStatus.INSTALLED, "", "");
        mod(s, merc, "Muelles rebajados -30 mm", ModCategory.SUSPENSION, "Eibach", 230, t.minusWeeks(3), ModStatus.PURCHASED, "", "Pendiente de montar");
        mod(s, merc, "Lámina tintada trasera", ModCategory.EXTERIOR, "3M", 120, null, ModStatus.WISHLIST, "", "");
        mod(s, merc, "Volante deportivo AMG", ModCategory.INTERIOR, "AMG", 380, null, ModStatus.WISHLIST, "", "");

        maint(s, merc, MaintenanceType.OIL, t.minusMonths(11).minusDays(20), 234_100, 89, "Aceite 5W-30 MB 229.51");
        maint(s, merc, MaintenanceType.ITV, t.minusMonths(11).minusDays(5), 235_000, 42, "Favorable");
        maint(s, merc, MaintenanceType.BRAKES, t.minusMonths(6), 241_800, 165, "Pastillas y discos delanteros");
        maint(s, merc, MaintenanceType.TYRES, t.minusMonths(3), 246_000, 360, "4 neumáticos Michelin Pilot Sport 5");
        maint(s, merc, MaintenanceType.BATTERY, t.minusMonths(1), 247_900, 115, "Varta 74Ah");

        // ------------------------------------------------------ Toyota Supra
        Car supra = s.save(new Car(0, "Toyota", "Supra", "RZ Twin Turbo (A80)", 1997, "3.0 2JZ-GTE",
                330, 142_300, "5678 JDM", "#ff2e88", "El proyecto de fin de semana."));
        mod(s, supra, "Turbo único Garrett GTX3582R", ModCategory.ENGINE, "Garrett", 2450, t.minusMonths(9), ModStatus.INSTALLED, "JDM Garage Sevilla", "Conversión single turbo");
        mod(s, supra, "Intercooler frontal", ModCategory.ENGINE, "HKS", 690, t.minusMonths(9), ModStatus.INSTALLED, "JDM Garage Sevilla", "");
        mod(s, supra, "Escape cat-back titanio", ModCategory.EXHAUST, "Tomei", 1150, t.minusMonths(6), ModStatus.INSTALLED, "", "");
        mod(s, supra, "Coilovers ajustables", ModCategory.SUSPENSION, "BC Racing", 980, t.minusMonths(4), ModStatus.INSTALLED, "JDM Garage Sevilla", "");
        mod(s, supra, "Llantas Volk TE37 18\"", ModCategory.WHEELS, "Rays", 2600, t.minusMonths(1), ModStatus.PURCHASED, "", "Bronce");
        mod(s, supra, "Asientos baquet", ModCategory.INTERIOR, "Bride", 1400, null, ModStatus.WISHLIST, "", "");

        maint(s, supra, MaintenanceType.OIL, t.minusMonths(5), 136_500, 120, "Motul 300V 10W-40");
        maint(s, supra, MaintenanceType.ITV, t.minusMonths(12).minusDays(4), 134_900, 42, "Favorable con homologaciones");
        maint(s, supra, MaintenanceType.TIMING, t.minusMonths(9), 133_000, 780, "Kit distribución + bomba de agua");

        // ------------------------------------------------------------- BMW M3
        Car bmw = s.save(new Car(0, "BMW", "M3", "Competition (E92)", 2012, "4.0 V8 S65",
                420, 98_200, "9012 KLM", "#3b82f6", ""));
        mod(s, bmw, "Escape Valvetronic", ModCategory.EXHAUST, "Akrapovič", 3200, t.minusMonths(2), ModStatus.INSTALLED, "BMW Motorsport Málaga", "");
        mod(s, bmw, "Faros Angel Eyes LCI", ModCategory.LIGHTING, "BMW", 450, t.minusMonths(1), ModStatus.INSTALLED, "", "");
        mod(s, bmw, "Splitter fibra de carbono", ModCategory.EXTERIOR, "Vorsteiner", 620, null, ModStatus.WISHLIST, "", "");

        maint(s, bmw, MaintenanceType.OIL, t.minusMonths(10), 90_100, 210, "Castrol Edge 10W-60");
        maint(s, bmw, MaintenanceType.FILTERS, t.minusMonths(4), 95_000, 95, "");
    }

    // Atajo para crear una modificación
    private static void mod(GarageService s, Car car, String name, ModCategory cat, String brand, double cost,
                            LocalDate date, ModStatus status, String workshop, String notes) {
        s.save(new Modification(0, car.id(), name, cat, brand, cost, date, status, workshop, notes));
    }

    // Atajo para crear un mantenimiento con la próxima revisión sugerida
    private static void maint(GarageService s, Car car, MaintenanceType type, LocalDate date, int km,
                              double cost, String notes) {
        s.save(new Maintenance(0, car.id(), type, date, km, cost,
                GarageService.suggestNextDate(type, date),
                GarageService.suggestNextMileage(type, km), notes));
    }
}
