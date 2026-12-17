package tn.isims.location.dto.request;

import jakarta.validation.constraints.*;
import tn.isims.location.entities.enums.TypeMaintenance;
import tn.isims.location.validation.PeriodeValide;

import java.math.BigDecimal;
import java.time.LocalDate;

@PeriodeValide(message = "La date de fin doit suivre la date de début")
public record MaintenanceRequest(@NotNull Long vehiculeId,
                                 @NotNull TypeMaintenance type,
                                 @NotNull LocalDate dateDebut,
                                 LocalDate dateFin,
                                 @PositiveOrZero BigDecimal cout,
                                 @Size(max = 1000) String description) {
}
