package tn.isims.location.dto.request;

import tn.isims.location.entities.enums.Carburant;
import tn.isims.location.entities.enums.StatutVehicule;

public record VehiculeCriteria(String q, Long agenceId, Long categorieId, StatutVehicule statut, Carburant carburant) {
}
