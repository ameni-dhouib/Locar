package tn.isims.location.dto.response;

import tn.isims.location.entities.enums.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReservationResponse(Long id, LocalDateTime dateDebut, LocalDateTime dateFin, StatutReservation statut,
                                  BigDecimal montantEstime, BigDecimal acompteRequis, BigDecimal acomptePaye,
                                  LocalDateTime dateCreation,
                                  Long clientId, String clientNom,
                                  Long vehiculeId, String vehiculeLibelle, String immatriculation, String categorie,
                                  Long agenceDepartId, String agenceDepartNom,
                                  Long agenceRetourId, String agenceRetourNom,
                                  Long contratId,
                                  List<LigneOptionResponse> options) {
}
