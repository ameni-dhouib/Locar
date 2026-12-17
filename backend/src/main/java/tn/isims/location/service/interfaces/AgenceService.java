package tn.isims.location.service.interfaces;

import tn.isims.location.dto.request.AgenceRequest;
import tn.isims.location.dto.response.AgenceResponse;

import java.util.List;

public interface AgenceService {
    List<AgenceResponse> lister();

    AgenceResponse trouver(Long id);

    AgenceResponse creer(AgenceRequest request);

    AgenceResponse modifier(Long id, AgenceRequest request);

    void supprimer(Long id);
}
