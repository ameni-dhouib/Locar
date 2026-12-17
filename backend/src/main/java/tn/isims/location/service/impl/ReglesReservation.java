package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tn.isims.location.dao.MaintenanceRepository;
import tn.isims.location.dao.ReservationRepository;
import tn.isims.location.entities.Categorie;
import tn.isims.location.entities.Client;
import tn.isims.location.entities.enums.StatutReservation;
import tn.isims.location.exception.BusinessException;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/** Règles de gestion R1, R2 et R3 appliquées à la création / confirmation d'une réservation. */
@Component
@RequiredArgsConstructor
public class ReglesReservation {
    public static final int AGE_MINIMUM = 21;
    public static final int ANCIENNETE_PERMIS = 2;
    public static final int ANCIENNETE_PERMIS_SUV_UTILITAIRE = 3;
    public static final int DUREE_MAX_JOURS = 30;

    private final ReservationRepository reservationRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final Clock clock;

    /** R3 : durée minimale 1 jour, maximale 30 jours, aucune réservation dans le passé. */
    public void verifierPeriode(LocalDateTime debut, LocalDateTime fin) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new BusinessException("R3_PERIODE", "La date de fin doit être postérieure à la date de début");
        }
        if (debut.isBefore(LocalDateTime.now(clock))) {
            throw new BusinessException("R3_PASSE", "Aucune réservation ne peut être faite dans le passé");
        }
        Duration duree = Duration.between(debut, fin);
        if (duree.compareTo(Duration.ofDays(1)) < 0) {
            throw new BusinessException("R3_DUREE_MIN", "La durée minimale de location est de 1 jour");
        }
        if (duree.compareTo(Duration.ofDays(DUREE_MAX_JOURS)) > 0) {
            throw new BusinessException("R3_DUREE_MAX", "La durée maximale de location est de " + DUREE_MAX_JOURS + " jours");
        }
    }

    /** R2 : au moins 21 ans et permis de plus de 2 ans (3 ans pour SUV / UTILITAIRE) à la date de début. */
    public void verifierConducteur(Client client, Categorie categorie, LocalDateTime debut) {
        LocalDate jour = debut.toLocalDate();
        int age = Period.between(client.getDateNaissance(), jour).getYears();
        if (age < AGE_MINIMUM) {
            throw new BusinessException("R2_AGE", "Le client doit avoir au moins " + AGE_MINIMUM
                    + " ans à la date de début de location (âge : " + age + " ans)");
        }
        int exige = categorie.exigePermisTroisAns() ? ANCIENNETE_PERMIS_SUV_UTILITAIRE : ANCIENNETE_PERMIS;
        // "plus de N ans" : la date d'obtention doit être antérieure à (début - N ans)
        if (!client.getDatePermis().isBefore(jour.minusYears(exige))) {
            throw new BusinessException("R2_PERMIS", "Le permis doit avoir plus de " + exige
                    + " ans pour la catégorie " + categorie.getLibelle());
        }
    }

    /** R1 : pas de chevauchement avec une réservation active (CONFIRMEE / EN_COURS) ni une maintenance. */
    public void verifierDisponibilite(Long vehiculeId, LocalDateTime debut, LocalDateTime fin, Long reservationExclue) {
        long resas = reservationRepository.countChevauchements(vehiculeId, debut, fin,
                StatutReservation.ACTIFS, reservationExclue);
        if (resas > 0) {
            throw new BusinessException("R1_INDISPONIBLE",
                    "Le véhicule est déjà réservé sur cette période", HttpStatus.CONFLICT);
        }
        long maint = maintenanceRepository.countChevauchements(vehiculeId, debut.toLocalDate(), fin.toLocalDate());
        if (maint > 0) {
            throw new BusinessException("R1_MAINTENANCE",
                    "Le véhicule est en maintenance sur cette période", HttpStatus.CONFLICT);
        }
    }
}
