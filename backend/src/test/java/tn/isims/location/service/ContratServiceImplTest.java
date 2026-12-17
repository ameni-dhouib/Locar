package tn.isims.location.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.isims.location.config.MetierProperties;
import tn.isims.location.dao.*;
import tn.isims.location.dto.request.RetourVehiculeRequest;
import tn.isims.location.entities.*;
import tn.isims.location.entities.enums.StatutReservation;
import tn.isims.location.entities.enums.StatutVehicule;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.exception.InvalidTransitionException;
import tn.isims.location.mapper.ContratMapper;
import tn.isims.location.service.impl.ContratServiceImpl;
import tn.isims.location.service.impl.CycleVieReservation;
import tn.isims.location.service.impl.ReglesReservation;

import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** R5 (transitions), R7 (pénalités), R8 (révision), R9 (transfert). */
@ExtendWith(MockitoExtension.class)
class ContratServiceImplTest {
    static final LocalDateTime FIN_PREVUE = LocalDateTime.of(2030, 6, 5, 10, 0);

    @Mock ContratRepository contratRepository;
    @Mock ReservationRepository reservationRepository;
    @Mock AgenceRepository agenceRepository;
    @Mock MaintenanceRepository maintenanceRepository;
    @Mock PaiementRepository paiementRepository;
    @Mock VehiculeRepository vehiculeRepository;
    @Mock ReglesReservation regles;
    @Mock ContratMapper mapper;

    ContratServiceImpl service;
    Agence sfax;
    Agence tunis;
    Vehicule vehicule;
    Reservation reservation;
    Contrat contrat;

    @BeforeEach
    void setUp() {
        MetierProperties props = new MetierProperties(new BigDecimal("50.00"), 200, new BigDecimal("0.20"),
                new BigDecimal("1.5"), 15000, new BigDecimal("0.30"));
        Clock clock = Clock.fixed(FIN_PREVUE.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        CycleVieReservation cycle = new CycleVieReservation(paiementRepository, vehiculeRepository, regles, props);
        service = new ContratServiceImpl(contratRepository, reservationRepository, agenceRepository,
                maintenanceRepository, cycle, mapper, props, clock);

        sfax = Agence.builder().id(1L).nom("Sfax").build();
        tunis = Agence.builder().id(2L).nom("Tunis").build();
        Categorie cat = Categorie.builder().id(1L).libelle("BERLINE").prixJournalier(new BigDecimal("60")).build();
        vehicule = Vehicule.builder().id(1L).immatriculation("120 TU 1").kilometrage(10000).agence(sfax).categorie(cat)
                .statut(StatutVehicule.LOUE).build();
        // 4 jours : 800 km inclus
        reservation = Reservation.builder().id(1L).vehicule(vehicule).agenceDepart(sfax).agenceRetour(sfax)
                .dateDebut(FIN_PREVUE.minusDays(4)).dateFin(FIN_PREVUE).statut(StatutReservation.EN_COURS)
                .montantEstime(new BigDecimal("240.00")).build();
        contrat = Contrat.builder().id(1L).reservation(reservation).dateRemise(FIN_PREVUE.minusDays(4))
                .kmDepart(10000).niveauCarburantDepart(100).build();
        lenient().when(contratRepository.findDetailById(1L)).thenReturn(Optional.of(contrat));
    }

    @Test
    void retourALHeure_sansFrais() {
        service.retournerVehicule(1L, new RetourVehiculeRequest(FIN_PREVUE, 10700, 100, null, null));
        assertThat(contrat.getPenaliteRetard()).isEqualByComparingTo("0");
        assertThat(contrat.getFraisKmSupplementaires()).isEqualByComparingTo("0");
        assertThat(contrat.getMontantFinal()).isEqualByComparingTo("240.00");
        assertThat(reservation.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(vehicule.getStatut()).isEqualTo(StatutVehicule.DISPONIBLE);   // R8
        assertThat(vehicule.getKilometrage()).isEqualTo(10700);                   // R8
    }

    @Test
    void r7_penaliteParJourDeRetardEntame_etKmSupplementaires() {
        // 1 jour et 1 heure de retard = 2 jours entamés -> 2 × 1,5 × 60 = 180 €
        // 1 000 km parcourus, 800 inclus -> 200 × 0,20 = 40 €
        service.retournerVehicule(1L, new RetourVehiculeRequest(FIN_PREVUE.plusDays(1).plusHours(1), 11000, 50, null, null));
        assertThat(contrat.getPenaliteRetard()).isEqualByComparingTo("180.00");
        assertThat(contrat.getFraisKmSupplementaires()).isEqualByComparingTo("40.00");
        assertThat(contrat.getMontantFinal()).isEqualByComparingTo("460.00");
    }

    @Test
    void r7_kilometrageRetourInferieurAuDepart_refuse() {
        assertThatThrownBy(() -> service.retournerVehicule(1L, new RetourVehiculeRequest(FIN_PREVUE, 9999, 100, null, null)))
                .isInstanceOf(BusinessException.class).hasFieldOrPropertyWithValue("code", "R7_KILOMETRAGE");
        assertThat(reservation.getStatut()).isEqualTo(StatutReservation.EN_COURS);
    }

    @Test
    void r8_passageEnMaintenanceAuSeuilDe15000Km() {
        vehicule.setKilometrage(14800);
        contrat.setKmDepart(14800);
        service.retournerVehicule(1L, new RetourVehiculeRequest(FIN_PREVUE, 15100, 100, null, null));
        assertThat(vehicule.getStatut()).isEqualTo(StatutVehicule.MAINTENANCE);
        verify(maintenanceRepository).save(any(Maintenance.class));
    }

    @Test
    void r9_retourDansUneAutreAgence_transfertEtFrais() {
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(tunis));
        service.retournerVehicule(1L, new RetourVehiculeRequest(FIN_PREVUE, 10500, 100, 2L, null));
        assertThat(contrat.getFraisTransfert()).isEqualByComparingTo("50.00");
        assertThat(vehicule.getAgence()).isEqualTo(tunis);
        assertThat(contrat.getMontantFinal()).isEqualByComparingTo("290.00");
    }

    @Test
    void r5_retourSurReservationNonEnCours_transitionInvalide() {
        reservation.setStatut(StatutReservation.CONFIRMEE);
        assertThatThrownBy(() -> service.retournerVehicule(1L, new RetourVehiculeRequest(FIN_PREVUE, 10500, 100, null, null)))
                .isInstanceOf(InvalidTransitionException.class);
    }

    @Test
    void r5_transitionsDuCycleDeVie() {
        assertThat(StatutReservation.EN_ATTENTE.peutPasserA(StatutReservation.CONFIRMEE)).isTrue();
        assertThat(StatutReservation.EN_ATTENTE.peutPasserA(StatutReservation.EN_COURS)).isFalse();
        assertThat(StatutReservation.CONFIRMEE.peutPasserA(StatutReservation.EN_COURS)).isTrue();
        assertThat(StatutReservation.EN_COURS.peutPasserA(StatutReservation.ANNULEE)).isFalse();
        assertThat(StatutReservation.EN_COURS.peutPasserA(StatutReservation.TERMINEE)).isTrue();
        assertThat(StatutReservation.TERMINEE.transitionsAutorisees()).isEmpty();
    }
}
