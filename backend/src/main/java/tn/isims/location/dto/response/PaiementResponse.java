package tn.isims.location.dto.response;

import tn.isims.location.entities.enums.ModePaiement;
import tn.isims.location.entities.enums.TypePaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaiementResponse(Long id, BigDecimal montant, LocalDateTime datePaiement, TypePaiement type,
                               ModePaiement mode, Long reservationId) {
}
