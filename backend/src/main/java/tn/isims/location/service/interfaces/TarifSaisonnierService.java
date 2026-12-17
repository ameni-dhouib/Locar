package tn.isims.location.service.interfaces;

import tn.isims.location.dto.request.TarifSaisonnierRequest;
import tn.isims.location.dto.response.TarifSaisonnierResponse;

import java.util.List;

public interface TarifSaisonnierService {
    List<TarifSaisonnierResponse> lister();

    TarifSaisonnierResponse trouver(Long id);

    TarifSaisonnierResponse creer(TarifSaisonnierRequest request);

    TarifSaisonnierResponse modifier(Long id, TarifSaisonnierRequest request);

    void supprimer(Long id);
}
