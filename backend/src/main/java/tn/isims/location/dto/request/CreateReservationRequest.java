package tn.isims.location.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import tn.isims.location.validation.PeriodeValide;

import java.time.LocalDateTime;
import java.util.List;

/** clientId est ignoré pour un CLIENT connecté (il réserve toujours pour lui-même). */
@PeriodeValide
public record CreateReservationRequest(
        Long clientId,
        @NotNull Long vehiculeId,
        Long agenceRetourId,
        @NotNull @Future LocalDateTime dateDebut,
        @NotNull @Future LocalDateTime dateFin,
        List<@Valid OptionChoixRequest> options) {
}
