package tn.isims.location.dto.request;

import jakarta.validation.constraints.*;
import tn.isims.location.entities.enums.RoleName;

import java.util.Set;

/** Création / modification d'un utilisateur par l'administrateur. Pour un AGENT, agenceId, nom et prenom sont requis. */
public record UtilisateurRequest(
        @NotBlank @Size(min = 4, max = 60) String username,
        @Size(min = 8, max = 100) String password,
        @NotBlank @Email String email,
        Boolean actif,
        @NotEmpty Set<RoleName> roles,
        Long agenceId,
        String nom,
        String prenom,
        String telephone) {
}
