package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.isims.location.config.MetierProperties;
import tn.isims.location.dao.PaiementRepository;
import tn.isims.location.dao.VehiculeRepository;
import tn.isims.location.entities.Reservation;
import tn.isims.location.entities.enums.StatutReservation;
import tn.isims.location.entities.enums.TypePaiement;
import tn.isims.location.exception.InvalidTransitionException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** R5 : cycle de vie du statut d'une réservation. Toute transition invalide lève une exception métier. */
@Component
@RequiredArgsConstructor
public class CycleVieReservation {
    private final PaiementRepository paiementRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ReglesReservation regles;
    private final MetierProperties metier;

    public void transition(Reservation r, StatutReservation cible) {
        if (!r.getStatut().peutPasserA(cible)) {
            throw new InvalidTransitionException(r.getStatut(), cible);
        }
        r.setStatut(cible);
    }

    public BigDecimal acompteRequis(Reservation r) {
        return r.getMontantEstime().multiply(metier.tauxAcompte()).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal acomptePaye(Reservation r) {
        return paiementRepository.sommeParType(r.getId(), TypePaiement.ACOMPTE);
    }

    /**
     * EN_ATTENTE -> CONFIRMEE dès que l'acompte de 30 % est payé.
     * La disponibilité (R1) est revérifiée sous verrou pessimiste : deux réservations EN_ATTENTE
     * concurrentes ne peuvent pas être confirmées toutes les deux.
     */
    public boolean confirmerSiAcompteSuffisant(Reservation r) {
        if (r.getStatut() != StatutReservation.EN_ATTENTE) return false;
        if (acomptePaye(r).compareTo(acompteRequis(r)) < 0) return false;
        vehiculeRepository.findByIdForUpdate(r.getVehicule().getId());
        regles.verifierDisponibilite(r.getVehicule().getId(), r.getDateDebut(), r.getDateFin(), r.getId());
        transition(r, StatutReservation.CONFIRMEE);
        return true;
    }
}
