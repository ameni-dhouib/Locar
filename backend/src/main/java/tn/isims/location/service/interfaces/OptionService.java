package tn.isims.location.service.interfaces;

import tn.isims.location.dto.request.OptionRequest;
import tn.isims.location.dto.response.OptionResponse;

import java.util.List;

public interface OptionService {
    List<OptionResponse> lister();

    OptionResponse trouver(Long id);

    OptionResponse creer(OptionRequest request);

    OptionResponse modifier(Long id, OptionRequest request);

    void supprimer(Long id);
}
