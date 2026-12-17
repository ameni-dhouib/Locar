package tn.isims.location.dto.response;

import tn.isims.location.entities.enums.BoiteVitesse;
import tn.isims.location.entities.enums.Carburant;
import tn.isims.location.entities.enums.StatutVehicule;

import java.math.BigDecimal;

public record VehiculeResponse(Long id, String immatriculation, String marque, String modele, Integer annee,
                               Integer kilometrage, Carburant carburant, BoiteVitesse boiteVitesse, Integer nbPlaces,
                               StatutVehicule statut, Long agenceId, String agenceNom, String agenceVille,
                               Long categorieId, String categorieLibelle, BigDecimal prixJournalier,
                               String photoUrl, String photoCredit) {
}
