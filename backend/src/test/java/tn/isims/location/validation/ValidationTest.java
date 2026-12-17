package tn.isims.location.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tn.isims.location.dto.request.SimulationRequest;
import tn.isims.location.dto.request.VehiculeRequest;
import tn.isims.location.entities.enums.BoiteVitesse;
import tn.isims.location.entities.enums.Carburant;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Contraintes personnalisées @PeriodeValide et @Immatriculation. */
class ValidationTest {
    static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void periodeValide_refuseFinAvantDebut() {
        LocalDateTime d = LocalDateTime.now().plusDays(5);
        Set<ConstraintViolation<SimulationRequest>> v = validator.validate(new SimulationRequest(1L, d, d.minusDays(1), null));
        assertThat(v).anyMatch(c -> c.getPropertyPath().toString().equals("dateFin")
                && c.getMessage().contains("postérieure"));
    }

    @Test
    void periodeValide_acceptePeriodeCorrecte() {
        LocalDateTime d = LocalDateTime.now().plusDays(5);
        assertThat(validator.validate(new SimulationRequest(1L, d, d.plusDays(2), null))).isEmpty();
    }

    private static VehiculeRequest vehicule(String immat) {
        return new VehiculeRequest(immat, "Renault", "Clio", 2023, 1000, Carburant.ESSENCE, BoiteVitesse.MANUELLE,
                5, null, 1L, 1L, null, null);
    }

    @Test
    void immatriculation_formatsValides() {
        assertThat(validator.validate(vehicule("123 TU 4567"))).isEmpty();
        assertThat(validator.validate(vehicule("12TU45"))).isEmpty();
        assertThat(validator.validate(vehicule("AB-123-CD"))).isEmpty();
    }

    @Test
    void immatriculation_formatInvalide() {
        assertThat(validator.validate(vehicule("XYZ"))).extracting(c -> c.getPropertyPath().toString())
                .containsExactly("immatriculation");
    }
}
