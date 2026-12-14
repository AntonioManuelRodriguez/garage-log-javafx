/**
 * Garage Log - Formatos de números, dinero y fechas.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Formatea los datos al estilo español: 1.234,50 €, 248.500 km, 14/12/2026.
 */
public final class Fmt {

    private static final Locale ES = Locale.forLanguageTag("es-ES");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Fmt() {
    }

    /** 1234.5 → "1.234,50 €" */
    public static String money(double v) {
        NumberFormat nf = NumberFormat.getNumberInstance(ES);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        nf.setGroupingUsed(true);
        return fixGrouping(nf.format(v)) + " €";
    }

    /** 1234.5 → "1.235 €" (sin decimales, para tarjetas grandes) */
    public static String moneyShort(double v) {
        NumberFormat nf = NumberFormat.getIntegerInstance(ES);
        nf.setGroupingUsed(true);
        return fixGrouping(nf.format(Math.round(v))) + " €";
    }

    /** 248500 → "248.500 km" */
    public static String km(int v) {
        return number(v) + " km";
    }

    /** 248500 → "248.500" */
    public static String number(long v) {
        NumberFormat nf = NumberFormat.getIntegerInstance(ES);
        nf.setGroupingUsed(true);
        return fixGrouping(nf.format(v));
    }

    /** Fecha → "14/12/2026" (o "—" si es null) */
    public static String date(LocalDate d) {
        return d == null ? "—" : DATE.format(d);
    }

    /** 2026-12 → "dic 26" (para el eje de las gráficas) */
    public static String month(YearMonth ym) {
        String m = ym.getMonth().getDisplayName(TextStyle.SHORT, ES).replace(".", "");
        return m + " " + String.valueOf(ym.getYear()).substring(2);
    }

    /** 2026-09 → "Sep" (para gráficas con muchos meses) */
    public static String monthShort(YearMonth ym) {
        String m = ym.getMonth().getDisplayName(TextStyle.SHORT, ES).replace(".", "");
        m = m.substring(0, Math.min(3, m.length()));
        return Character.toUpperCase(m.charAt(0)) + m.substring(1);
    }

    /** Conversor para los ejes de las gráficas: 3000 → "3.000 €" */
    public static javafx.util.StringConverter<Number> axisEuros() {
        return new javafx.util.StringConverter<>() {
            @Override
            public String toString(Number n) {
                return number(Math.round(n.doubleValue())) + " €";
            }

            @Override
            public Number fromString(String s) {
                return 0;
            }
        };
    }

    // En español los miles de 4 cifras no llevan punto (1234), pero en una app queda mejor con punto.
    private static String fixGrouping(String s) {
        if (s.matches("-?\\d{4}(,\\d+)?")) {
            int start = s.startsWith("-") ? 2 : 1;
            return s.substring(0, start) + "." + s.substring(start);
        }
        return s;
    }
}
