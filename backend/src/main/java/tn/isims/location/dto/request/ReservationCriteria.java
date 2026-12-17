package tn.isims.location.dto.request;

import org.springframework.format.annotation.DateTimeFormat;
import tn.isims.location.entities.enums.StatutReservation;

import java.time.LocalDate;

/** Critères de la recherche multicritère des réservations. */
public record ReservationCriteria(Long clientId,
                                  Long vehiculeId,
                                  StatutReservation statut,
                                  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
                                  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
                                  Long agenceId) {
    public ReservationCriteria withClientId(Long id) {
        return new ReservationCriteria(id, vehiculeId, statut, du, au, agenceId);
    }

    public ReservationCriteria withAgenceId(Long id) {
        return new ReservationCriteria(clientId, vehiculeId, statut, du, au, id);
    }
}
