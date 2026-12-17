package tn.isims.location.dto.response;

import java.util.Set;

public record UtilisateurResponse(Long id, String username, String email, boolean actif, Set<String> roles,
                                  Long agenceId, String agenceNom, Long clientId) {
}
