package tn.isims.location.dto.request;

import jakarta.validation.constraints.*;
import tn.isims.location.validation.PeriodeValide;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@PeriodeValide
public record TarifSaisonnierRequest(String libelle,
                                     @NotNull LocalDate dateDebut,
                                     @NotNull LocalDate dateFin,
                                     @NotNull @DecimalMin(value = "0.1") @DecimalMax("5.0") BigDecimal coefficient,
                                     @NotEmpty Set<Long> categorieIds) {
}
