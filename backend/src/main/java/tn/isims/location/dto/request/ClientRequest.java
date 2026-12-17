package tn.isims.location.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record ClientRequest(
        @NotBlank String nom,
        @NotBlank String prenom,
        @NotBlank @Email String email,
        @Pattern(regexp = "^\\+?[0-9 ]{8,15}$", message = "numéro de téléphone invalide") String telephone,
        @NotNull @Past LocalDate dateNaissance,
        @NotBlank @Size(max = 30) String numeroPermis,
        @NotNull @PastOrPresent LocalDate datePermis) {
}
