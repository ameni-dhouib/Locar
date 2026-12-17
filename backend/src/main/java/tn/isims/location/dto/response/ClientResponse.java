package tn.isims.location.dto.response;

import java.time.LocalDate;

public record ClientResponse(Long id, String nom, String prenom, String email, String telephone,
                             LocalDate dateNaissance, String numeroPermis, LocalDate datePermis, boolean supprime) {
}
