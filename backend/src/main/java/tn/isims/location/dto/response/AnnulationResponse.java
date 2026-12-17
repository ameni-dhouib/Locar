package tn.isims.location.dto.response;

import tn.isims.location.entities.enums.StatutReservation;

import java.math.BigDecimal;

/** R6 : résultat (ou prévision) d'une annulation. */
public record AnnulationResponse(Long reservationId, StatutReservation statut, long heuresAvantDebut,
                                 BigDecimal acomptePaye, int pourcentageRembourse,
                                 BigDecimal montantRembourse, BigDecimal montantRetenu, String regle) {
}
