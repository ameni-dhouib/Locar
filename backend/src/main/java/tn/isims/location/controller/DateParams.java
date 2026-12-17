package tn.isims.location.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** Accepte une date ISO (2025-07-01, heure par défaut 10:00) ou une date-heure ISO (2025-07-01T09:30). */
final class DateParams {
    static final LocalTime HEURE_PAR_DEFAUT = LocalTime.of(10, 0);

    private DateParams() {
    }

    static LocalDateTime parse(String valeur) {
        try {
            if (valeur.contains("T")) return LocalDateTime.parse(valeur);
            return LocalDate.parse(valeur).atTime(HEURE_PAR_DEFAUT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date invalide : " + valeur);
        }
    }
}
