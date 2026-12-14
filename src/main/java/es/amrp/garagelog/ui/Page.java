/**
 * Garage Log - Pantallas de la app.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.ui;

import es.amrp.garagelog.ui.component.Icons;

/**
 * Secciones del menú lateral.
 */
public enum Page {
    DASHBOARD("Dashboard", Icons.DASHBOARD),
    GARAGE("Mi garaje", Icons.CAR),
    MODS("Modificaciones", Icons.BOLT),
    MAINTENANCE("Mantenimiento", Icons.WRENCH),
    STATS("Estadísticas", Icons.CHART);

    private final String label;
    private final String icon;

    Page(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String label() {
        return label;
    }

    public String icon() {
        return icon;
    }
}
