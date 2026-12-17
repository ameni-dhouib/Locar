package tn.isims.location.service.impl;

import java.time.Duration;
import java.time.LocalDateTime;

public final class DureeUtils {
    public static final long MINUTES_PAR_JOUR = 24 * 60;

    private DureeUtils() {
    }

    /** Nombre de jours facturés : tout jour entamé est dû (minimum 1). */
    public static long nbJours(LocalDateTime debut, LocalDateTime fin) {
        long minutes = Duration.between(debut, fin).toMinutes();
        return Math.max(1, (minutes + MINUTES_PAR_JOUR - 1) / MINUTES_PAR_JOUR);
    }

    /** Nombre de jours entamés au-delà de "prevu" (0 si "effectif" n'est pas postérieur). */
    public static long joursEntames(LocalDateTime prevu, LocalDateTime effectif) {
        long minutes = Duration.between(prevu, effectif).toMinutes();
        if (minutes <= 0) return 0;
        return (minutes + MINUTES_PAR_JOUR - 1) / MINUTES_PAR_JOUR;
    }
}
