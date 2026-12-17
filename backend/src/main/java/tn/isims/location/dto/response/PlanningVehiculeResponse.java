package tn.isims.location.dto.response;

import java.util.List;

public record PlanningVehiculeResponse(Long vehiculeId, String immatriculation, String libelle, String categorie,
                                       String agence, String statut, List<PlanningEvenementResponse> evenements) {
}
