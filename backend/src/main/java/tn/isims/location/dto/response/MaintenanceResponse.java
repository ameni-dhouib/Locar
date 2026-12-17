package tn.isims.location.dto.response;

import tn.isims.location.entities.enums.TypeMaintenance;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceResponse(Long id, TypeMaintenance type, LocalDate dateDebut, LocalDate dateFin,
                                  BigDecimal cout, String description, Long vehiculeId, String immatriculation) {
}
