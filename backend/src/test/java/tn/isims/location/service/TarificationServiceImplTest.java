package tn.isims.location.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.isims.location.config.MetierProperties;
import tn.isims.location.dao.TarifSaisonnierRepository;
import tn.isims.location.dto.response.SimulationResponse;
import tn.isims.location.entities.Categorie;
import tn.isims.location.entities.Option;
import tn.isims.location.entities.TarifSaisonnier;
import tn.isims.location.service.impl.TarificationServiceImpl;
import tn.isims.location.service.interfaces.OptionQuantite;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/** R4 : tarification. */
@ExtendWith(MockitoExtension.class)
class TarificationServiceImplTest {
    @Mock
    TarifSaisonnierRepository tarifRepository;

    TarificationServiceImpl service;
    Categorie citadine;

    @BeforeEach
    void setUp() {
        MetierProperties props = new MetierProperties(new BigDecimal("50"), 200, new BigDecimal("0.20"),
                new BigDecimal("1.5"), 15000, new BigDecimal("0.30"));
        service = new TarificationServiceImpl(tarifRepository, props);
        citadine = Categorie.builder().id(1L).libelle("CITADINE").prixJournalier(new BigDecimal("40"))
                .caution(new BigDecimal("500")).build();
    }

    private static LocalDateTime j(int jour) {
        return LocalDate.of(2030, 6, jour).atTime(10, 0);
    }

    @Test
    @DisplayName("3 jours sans saison ni option : 3 × 40 = 120 €, pas de remise, acompte 30 %")
    void prixDeBase() {
        when(tarifRepository.findApplicables(eq(1L), any(), any())).thenReturn(List.of());
        SimulationResponse s = service.calculer(citadine, j(1), j(4), List.of());
        assertThat(s.nbJours()).isEqualTo(3);
        assertThat(s.total()).isEqualByComparingTo("120.00");
        assertThat(s.tauxRemise()).isEqualByComparingTo("0");
        assertThat(s.acompte()).isEqualByComparingTo("36.00");
    }

    @Test
    @DisplayName("Tout jour entamé est facturé : 1 jour et 2 heures = 2 jours")
    void jourEntame() {
        when(tarifRepository.findApplicables(eq(1L), any(), any())).thenReturn(List.of());
        SimulationResponse s = service.calculer(citadine, j(1), j(2).plusHours(2), List.of());
        assertThat(s.nbJours()).isEqualTo(2);
    }

    @Test
    @DisplayName("Options : prix/jour × quantité × jours")
    void options() {
        when(tarifRepository.findApplicables(eq(1L), any(), any())).thenReturn(List.of());
        Option gps = Option.builder().id(1L).libelle("GPS").prixParJour(new BigDecimal("5")).build();
        Option siege = Option.builder().id(2L).libelle("Siège bébé").prixParJour(new BigDecimal("4")).build();
        SimulationResponse s = service.calculer(citadine, j(1), j(3),
                List.of(new OptionQuantite(gps, 1), new OptionQuantite(siege, 2)));
        // location 80 + GPS 10 + sièges 16
        assertThat(s.coutOptions()).isEqualByComparingTo("26.00");
        assertThat(s.total()).isEqualByComparingTo("106.00");
    }

    @Test
    @DisplayName("Remise de 10 % à partir de 7 jours")
    void remise7Jours() {
        when(tarifRepository.findApplicables(eq(1L), any(), any())).thenReturn(List.of());
        SimulationResponse s = service.calculer(citadine, j(1), j(8), List.of());
        assertThat(s.nbJours()).isEqualTo(7);
        assertThat(s.sousTotal()).isEqualByComparingTo("280.00");
        assertThat(s.remise()).isEqualByComparingTo("28.00");
        assertThat(s.total()).isEqualByComparingTo("252.00");
    }

    @Test
    @DisplayName("Remise de 15 % à partir de 15 jours")
    void remise15Jours() {
        when(tarifRepository.findApplicables(eq(1L), any(), any())).thenReturn(List.of());
        SimulationResponse s = service.calculer(citadine, j(1), j(16), List.of());
        assertThat(s.nbJours()).isEqualTo(15);
        assertThat(s.total()).isEqualByComparingTo("510.00"); // 600 - 15 %
    }

    @Test
    @DisplayName("Coefficient saisonnier appliqué jour par jour quand la période chevauche deux saisons")
    void chevauchementSaisons() {
        TarifSaisonnier haute = TarifSaisonnier.builder().dateDebut(LocalDate.of(2030, 6, 3))
                .dateFin(LocalDate.of(2030, 8, 31)).coefficient(new BigDecimal("1.50")).build();
        when(tarifRepository.findApplicables(eq(1L), any(), any())).thenReturn(List.of(haute));
        // 1er et 2 juin : 40 € ; 3 et 4 juin : 60 €
        SimulationResponse s = service.calculer(citadine, j(1), j(5), List.of());
        assertThat(s.prixLocation()).isEqualByComparingTo("200.00");
        assertThat(s.detailJours()).extracting(d -> d.coefficient().toPlainString())
                .containsExactly("1", "1", "1.50", "1.50");
    }
}
