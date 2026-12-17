package tn.isims.location.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ContratResponse(Long id, Long reservationId, LocalDateTime dateRemise, LocalDateTime dateRetourEffective,
                              Integer kmDepart, Integer kmRetour, Integer niveauCarburantDepart,
                              Integer niveauCarburantRetour, String observations,
                              BigDecimal montantLocation, BigDecimal penaliteRetard, BigDecimal fraisKmSupplementaires,
                              BigDecimal fraisTransfert, BigDecimal montantFinal,
                              String clientNom, String vehiculeLibelle, String immatriculation,
                              String agenceDepartNom, String agenceRetourNom) {
}
