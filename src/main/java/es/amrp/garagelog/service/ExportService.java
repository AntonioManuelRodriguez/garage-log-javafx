/**
 * Garage Log - Exportación del historial a CSV.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.service;

import es.amrp.garagelog.model.Car;
import es.amrp.garagelog.model.Maintenance;
import es.amrp.garagelog.model.Modification;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Genera un CSV con todo el historial de un coche (modificaciones y mantenimientos).
 * Usa punto y coma como separador y BOM UTF-8 para que Excel lo abra bien en español.
 */
public class ExportService {

    private final GarageService service;

    public ExportService(GarageService service) {
        this.service = service;
    }

    /**
     * Escribe el historial del coche en el fichero indicado.
     *
     * @return número de filas exportadas (sin contar la cabecera)
     */
    public int exportCarHistory(Car car, Path file) throws IOException {
        int rows = 0;
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write('﻿'); // BOM para Excel
            w.write("Tipo;Fecha;Concepto;Categoría;Estado;Km;Coste (€);Notas\n");
            for (Modification m : service.modsOf(car.id())) {
                w.write(String.join(";",
                        "Modificación",
                        m.date() == null ? "" : m.date().toString(),
                        csv(m.name() + (blank(m.brand()) ? "" : " (" + m.brand() + ")")),
                        m.category().label(),
                        m.status().label(),
                        "",
                        money(m.cost()),
                        csv(m.notes())));
                w.write('\n');
                rows++;
            }
            for (Maintenance m : service.maintenanceOf(car.id())) {
                w.write(String.join(";",
                        "Mantenimiento",
                        m.date().toString(),
                        csv(m.type().label()),
                        "",
                        "",
                        String.valueOf(m.mileage()),
                        money(m.cost()),
                        csv(m.notes())));
                w.write('\n');
                rows++;
            }
            w.write(";;;;;TOTAL;" + money(service.totalSpent(car.id())) + ";\n");
        }
        return rows;
    }

    /** Nombre de fichero propuesto: garage-log_mercedes-benz-clase-b.csv */
    public static String suggestedFileName(Car car) {
        String slug = car.displayName().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return "garage-log_" + slug + ".csv";
    }

    // Escapa un campo de texto para CSV (comillas y separadores)
    private static String csv(String s) {
        if (s == null) {
            return "";
        }
        String clean = s.replace("\n", " ").replace("\"", "\"\"");
        return clean.contains(";") ? "\"" + clean + "\"" : clean;
    }

    // Formato de dinero con coma decimal, como en España
    private static String money(double v) {
        return String.format(Locale.forLanguageTag("es-ES"), "%.2f", v);
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
