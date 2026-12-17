package tn.isims.location.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Remise des clés : création du contrat (kmDepart = kilométrage actuel du véhicule). */
public record RemiseVehiculeRequest(@NotNull @Min(0) @Max(100) Integer niveauCarburantDepart,
                                    @Size(max = 1000) String observations) {
}
