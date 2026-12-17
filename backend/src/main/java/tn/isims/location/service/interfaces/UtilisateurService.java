package tn.isims.location.service.interfaces;

import tn.isims.location.dto.request.UtilisateurRequest;
import tn.isims.location.dto.response.UtilisateurResponse;

import java.util.List;

public interface UtilisateurService {
    List<UtilisateurResponse> lister();

    UtilisateurResponse trouver(Long id);

    UtilisateurResponse creer(UtilisateurRequest request);

    UtilisateurResponse modifier(Long id, UtilisateurRequest request);

    /** Désactivation du compte (les utilisateurs ne sont pas supprimés physiquement). */
    void desactiver(Long id);
}
