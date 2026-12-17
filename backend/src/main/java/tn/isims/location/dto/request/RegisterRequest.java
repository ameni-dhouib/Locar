package tn.isims.location.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/** Inscription d'un client : crée l'Utilisateur (rôle CLIENT) et le profil Client associé. */
public record RegisterRequest(
        @NotBlank @Size(min = 4, max = 60) @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "caractères autorisés : lettres, chiffres, . _ -") String username,
        @NotBlank @Size(min = 8, max = 100, message = "8 caractères minimum") String password,
        @NotBlank @Email String email,
        @NotBlank String nom,
        @NotBlank String prenom,
        @Pattern(regexp = "^\\+?[0-9 ]{8,15}$", message = "numéro de téléphone invalide") String telephone,
        @NotNull @Past LocalDate dateNaissance,
        @NotBlank @Size(max = 30) String numeroPermis,
        @NotNull @PastOrPresent LocalDate datePermis) {
}
