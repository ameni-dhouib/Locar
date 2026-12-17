package tn.isims.location.service.interfaces;

import tn.isims.location.dto.response.StatistiquesActiviteResponse;
import tn.isims.location.dto.response.StatistiquesFlotteResponse;

public interface StatistiqueService {
    StatistiquesFlotteResponse flotte(int annee);

    StatistiquesActiviteResponse activite(int annee);
}
