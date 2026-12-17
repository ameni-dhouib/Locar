package tn.isims.location.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.isims.location.dao.MaintenanceRepository;
import tn.isims.location.dao.ReservationRepository;
import tn.isims.location.entities.Categorie;
import tn.isims.location.entities.Client;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.service.impl.ReglesReservation;

import java.time.*;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/** R1, R2, R3. */
@ExtendWith(MockitoExtension.class)
class ReglesReservationTest {
    static final LocalDateTime MAINTENANT = LocalDateTime.of(2030, 5, 1, 12, 0);

    @Mock
    ReservationRepository reservationRepository;
    @Mock
    MaintenanceRepository maintenanceRepository;

    ReglesReservation regles;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(MAINTENANT.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        regles = new ReglesReservation(reservationRepository, maintenanceRepository, clock);
    }

    /* ---------------- R3 ---------------- */
    @Test
    void r3_refuseReservationDansLePasse() {
        assertThatThrownBy(() -> regles.verifierPeriode(MAINTENANT.minusHours(1), MAINTENANT.plusDays(2)))
                .isInstanceOf(BusinessException.class).hasFieldOrPropertyWithValue("code", "R3_PASSE");
    }

    @Test
    void r3_refuseMoinsDUnJour() {
        assertThatThrownBy(() -> regles.verifierPeriode(MAINTENANT.plusDays(1), MAINTENANT.plusDays(1).plusHours(10)))
                .hasFieldOrPropertyWithValue("code", "R3_DUREE_MIN");
    }

    @Test
    void r3_refusePlusDe30Jours() {
        assertThatThrownBy(() -> regles.verifierPeriode(MAINTENANT.plusDays(1), MAINTENANT.plusDays(32)))
                .hasFieldOrPropertyWithValue("code", "R3_DUREE_MAX");
    }

    @Test
    void r3_accepte30JoursPile() {
        assertThatCode(() -> regles.verifierPeriode(MAINTENANT.plusDays(1), MAINTENANT.plusDays(31)))
                .doesNotThrowAnyException();
    }

    /* ---------------- R2 ---------------- */
    private static Client client(LocalDate naissance, LocalDate permis) {
        return Client.builder().dateNaissance(naissance).datePermis(permis).build();
    }

    private static Categorie cat(String libelle) {
        return Categorie.builder().libelle(libelle).build();
    }

    @Test
    void r2_refuseMoinsDe21Ans() {
        Client c = client(LocalDate.of(2010, 1, 1), LocalDate.of(2027, 1, 1));
        assertThatThrownBy(() -> regles.verifierConducteur(c, cat("CITADINE"), MAINTENANT.plusDays(1)))
                .hasFieldOrPropertyWithValue("code", "R2_AGE");
    }

    @Test
    void r2_refusePermisDeMoinsDe2Ans() {
        Client c = client(LocalDate.of(1990, 1, 1), LocalDate.of(2029, 1, 1));
        assertThatThrownBy(() -> regles.verifierConducteur(c, cat("CITADINE"), MAINTENANT.plusDays(1)))
                .hasFieldOrPropertyWithValue("code", "R2_PERMIS");
    }

    @Test
    void r2_suvExigePermisDePlusDe3Ans() {
        Client c = client(LocalDate.of(1990, 1, 1), LocalDate.of(2027, 6, 1)); // ~2 ans et 11 mois
        assertThatCode(() -> regles.verifierConducteur(c, cat("BERLINE"), MAINTENANT.plusDays(1))).doesNotThrowAnyException();
        assertThatThrownBy(() -> regles.verifierConducteur(c, cat("SUV"), MAINTENANT.plusDays(1)))
                .hasFieldOrPropertyWithValue("code", "R2_PERMIS");
        assertThatThrownBy(() -> regles.verifierConducteur(c, cat("UTILITAIRE"), MAINTENANT.plusDays(1)))
                .hasFieldOrPropertyWithValue("code", "R2_PERMIS");
    }

    /* ---------------- R1 ---------------- */
    @Test
    void r1_refuseChevauchementAvecReservationActive() {
        when(reservationRepository.countChevauchements(eq(1L), any(), any(), anyCollection(), isNull())).thenReturn(1L);
        assertThatThrownBy(() -> regles.verifierDisponibilite(1L, MAINTENANT.plusDays(1), MAINTENANT.plusDays(3), null))
                .hasFieldOrPropertyWithValue("code", "R1_INDISPONIBLE");
    }

    @Test
    void r1_refuseChevauchementAvecMaintenance() {
        when(reservationRepository.countChevauchements(eq(1L), any(), any(), anyCollection(), isNull())).thenReturn(0L);
        when(maintenanceRepository.countChevauchements(eq(1L), any(), any())).thenReturn(1L);
        assertThatThrownBy(() -> regles.verifierDisponibilite(1L, MAINTENANT.plusDays(1), MAINTENANT.plusDays(3), null))
                .hasFieldOrPropertyWithValue("code", "R1_MAINTENANCE");
    }

    @Test
    void r1_accepteVehiculeLibre() {
        when(reservationRepository.countChevauchements(eq(1L), any(), any(), anyCollection(), isNull())).thenReturn(0L);
        when(maintenanceRepository.countChevauchements(eq(1L), any(), any())).thenReturn(0L);
        assertThatCode(() -> regles.verifierDisponibilite(1L, MAINTENANT.plusDays(1), MAINTENANT.plusDays(3), null))
                .doesNotThrowAnyException();
    }
}
