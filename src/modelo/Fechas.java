package modelo;

import java.text.SimpleDateFormat;
import java.util.Date;

/** Utilidades de formato de fecha y hora para la interfaz. */
public final class Fechas {
    private Fechas() {
    }

    public static String formato(Date fecha) {
        if (fecha == null) {
            return "-";
        }
        return new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(fecha);
    }

    /** Fecha y hora sin segundos, para tablas. */
    public static String formatoCorto(Date fecha) {
        return fecha == null ? "-" : new SimpleDateFormat("dd/MM/yyyy HH:mm").format(fecha);
    }

    /** Tiempo transcurrido entre la fecha y ahora, en texto legible. */
    public static String antiguedad(Date desde) {
        if (desde == null) {
            return "-";
        }
        long seg = Math.max(0, (System.currentTimeMillis() - desde.getTime()) / 1000);
        long d = seg / 86400, h = (seg % 86400) / 3600, m = (seg % 3600) / 60;
        if (d > 0) {
            return d + " d " + h + " h";
        }
        if (h > 0) {
            return h + " h " + m + " min";
        }
        return m + " min " + (seg % 60) + " s";
    }
}
