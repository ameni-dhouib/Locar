package tn.isims.location.dto.response;

/** Résultat de la recherche de véhicules disponibles, avec le prix calculé pour la période. */
public record VehiculeDisponibleResponse(VehiculeResponse vehicule, SimulationResponse prix) {
}
