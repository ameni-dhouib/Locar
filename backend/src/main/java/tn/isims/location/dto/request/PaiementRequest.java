package tn.isims.location.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import tn.isims.location.entities.enums.ModePaiement;
import tn.isims.location.entities.enums.TypePaiement;

import java.math.BigDecimal;

public record PaiementRequest(@NotNull Long reservationId,
                              @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal montant,
                              @NotNull TypePaiement type,
                              @NotNull ModePaiement mode) {
}
