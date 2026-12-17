package tn.isims.location.dto.request;

import jakarta.validation.constraints.NotNull;
import tn.isims.location.entities.enums.ModePaiement;

public record AcompteRequest(@NotNull ModePaiement mode) {
}
