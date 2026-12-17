package tn.isims.location.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import tn.isims.location.validation.PeriodeValide;

import java.time.LocalDateTime;
import java.util.List;

/** Calcul du prix sans enregistrement. */
@PeriodeValide
public record SimulationRequest(
        @NotNull Long vehiculeId,
        @NotNull @Future LocalDateTime dateDebut,
        @NotNull @Future LocalDateTime dateFin,
        List<@Valid OptionChoixRequest> options) {
}
