package tn.isims.location.dto.request;

import jakarta.validation.constraints.*;
import tn.isims.location.entities.enums.BoiteVitesse;
import tn.isims.location.entities.enums.Carburant;
import tn.isims.location.entities.enums.StatutVehicule;
import tn.isims.location.validation.Immatriculation;

public record VehiculeRequest(
        @NotBlank @Immatriculation String immatriculation,
        @NotBlank String marque,
        @NotBlank String modele,
        @Min(1990) @Max(2100) Integer annee,
        @NotNull @PositiveOrZero Integer kilometrage,
        @NotNull Carburant carburant,
        @NotNull BoiteVitesse boiteVitesse,
        @NotNull @Min(1) @Max(9) Integer nbPlaces,
        StatutVehicule statut,
        @NotNull Long agenceId,
        @NotNull Long categorieId,
        @Size(max = 500) @Pattern(regexp = "^https?://[^ ]+$", message = "doit être une URL http(s)") String photoUrl,
        @Size(max = 255) String photoCredit) {
}
