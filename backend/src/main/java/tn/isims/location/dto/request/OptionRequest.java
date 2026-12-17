package tn.isims.location.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record OptionRequest(@NotBlank String libelle,
                            @NotNull @DecimalMin("0.0") BigDecimal prixParJour) {
}
