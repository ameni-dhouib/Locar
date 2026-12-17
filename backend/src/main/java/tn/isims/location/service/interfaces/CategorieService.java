package tn.isims.location.service.interfaces;

import tn.isims.location.dto.request.CategorieRequest;
import tn.isims.location.dto.response.CategorieResponse;

import java.util.List;

public interface CategorieService {
    List<CategorieResponse> lister();

    CategorieResponse trouver(Long id);

    CategorieResponse creer(CategorieRequest request);

    CategorieResponse modifier(Long id, CategorieRequest request);

    void supprimer(Long id);
}
