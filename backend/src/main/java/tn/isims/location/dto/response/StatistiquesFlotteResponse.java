package tn.isims.location.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record StatistiquesFlotteResponse(long nbVehicules, BigDecimal tauxOccupation,
                                         List<StatItem> parStatut, List<StatItem> parCategorie,
                                         List<StatItem> parAgence, List<StatItem> maintenancesParType,
                                         List<StatItem> coutMaintenanceParMois) {
}
