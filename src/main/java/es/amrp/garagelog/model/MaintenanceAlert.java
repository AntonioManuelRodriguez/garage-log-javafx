/**
 * Garage Log - Aviso de próximo mantenimiento.
 *
 * @author Antonio Manuel Rodriguez Palenzuela
 * @version 1.0
 * @date 14/12/2026
 */
package es.amrp.garagelog.model;

/**
 * Aviso calculado a partir del último mantenimiento de un tipo para un coche.
 *
 * @param car         coche afectado
 * @param maintenance último mantenimiento registrado de ese tipo
 * @param level       urgencia
 * @param daysLeft    días que faltan (negativo si ya pasó; Integer.MAX_VALUE si no hay fecha)
 * @param kmLeft      km que faltan (negativo si ya se pasó; Integer.MAX_VALUE si no hay km)
 */
public record MaintenanceAlert(
        Car car,
        Maintenance maintenance,
        AlertLevel level,
        long daysLeft,
        int kmLeft) {

    /** Texto corto tipo "en 12 días · 1.200 km" o "vencido hace 5 días". */
    public String summary() {
        StringBuilder sb = new StringBuilder();
        if (daysLeft != Integer.MAX_VALUE) {
            if (daysLeft < 0) {
                sb.append("vencido hace ").append(-daysLeft).append(" días");
            } else if (daysLeft == 0) {
                sb.append("hoy");
            } else {
                sb.append("en ").append(daysLeft).append(" días");
            }
        }
        if (kmLeft != Integer.MAX_VALUE) {
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append(kmLeft < 0
                    ? "pasado " + String.format("%,d", -kmLeft).replace(',', '.') + " km"
                    : "faltan " + String.format("%,d", kmLeft).replace(',', '.') + " km");
        }
        return sb.toString();
    }
}
