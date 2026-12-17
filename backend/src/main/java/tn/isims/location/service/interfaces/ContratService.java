package tn.isims.location.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.isims.location.dto.request.ContratUpdateRequest;
import tn.isims.location.dto.request.RemiseVehiculeRequest;
import tn.isims.location.dto.request.RetourVehiculeRequest;
import tn.isims.location.dto.response.ContratResponse;

public interface ContratService {
    /** R5 : remise des clés, création du contrat, CONFIRMEE -> EN_COURS. */
    ContratResponse remettreVehicule(Long reservationId, RemiseVehiculeRequest request);

    /** R5, R7, R8, R9 : retour du véhicule, calcul des frais, EN_COURS -> TERMINEE. */
    ContratResponse retournerVehicule(Long contratId, RetourVehiculeRequest request);

    ContratResponse modifier(Long contratId, ContratUpdateRequest request);

    ContratResponse trouver(Long id);

    Page<ContratResponse> rechercher(Pageable pageable);

    /** Document du contrat (HTML imprimable) pour le téléchargement. */
    String document(Long id);
}
