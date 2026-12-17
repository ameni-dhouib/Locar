package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.ReservationRepository;
import tn.isims.location.entities.Reservation;
import tn.isims.location.entities.enums.StatutReservation;
import tn.isims.location.service.interfaces.NotificationService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Rappels par e-mail la veille du départ et la veille du retour (@Scheduled). */
@Slf4j
@Component
@RequiredArgsConstructor
public class RappelScheduler {
    private final ReservationRepository reservationRepository;
    private final NotificationService notificationService;
    private final Clock clock;

    @Scheduled(cron = "${app.rappels.cron}")
    @Transactional
    public void envoyerRappels() {
        LocalDate demain = LocalDate.now(clock).plusDays(1);
        LocalDateTime debut = demain.atStartOfDay();
        LocalDateTime fin = demain.plusDays(1).atStartOfDay();

        List<Reservation> departs = reservationRepository
                .findByStatutAndDateDebutBetweenAndRappelDepartEnvoyeFalse(StatutReservation.CONFIRMEE, debut, fin);
        departs.forEach(r -> {
            notificationService.rappelDepart(r);
            r.setRappelDepartEnvoye(true);
        });

        List<Reservation> retours = reservationRepository
                .findByStatutAndDateFinBetweenAndRappelRetourEnvoyeFalse(StatutReservation.EN_COURS, debut, fin);
        retours.forEach(r -> {
            notificationService.rappelRetour(r);
            r.setRappelRetourEnvoye(true);
        });
        log.info("Rappels envoyés : {} départ(s), {} retour(s) pour le {}", departs.size(), retours.size(), demain);
    }
}
