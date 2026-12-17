package tn.isims.location.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record StatistiquesActiviteResponse(int annee, BigDecimal chiffreAffairesAnnuel, long nbClients,
                                           List<StatItem> chiffreAffairesParMois, List<StatItem> reservationsParMois,
                                           List<StatItem> reservationsParStatut, List<StatItem> reservationsParCategorie,
                                           List<StatItem> reservationsParAgence) {
}
