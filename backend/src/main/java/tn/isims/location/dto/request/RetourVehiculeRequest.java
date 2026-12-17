package tn.isims.location.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/** Retour du véhicule. dateRetourEffective par défaut = maintenant ; agenceRetourId par défaut = agence prévue. */
public record RetourVehiculeRequest(@PastOrPresent LocalDateTime dateRetourEffective,
                                    @NotNull @PositiveOrZero Integer kmRetour,
                                    @NotNull @Min(0) @Max(100) Integer niveauCarburantRetour,
                                    Long agenceRetourId,
                                    @Size(max = 1000) String observations) {
}
