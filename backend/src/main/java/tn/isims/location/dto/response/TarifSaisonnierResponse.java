package tn.isims.location.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TarifSaisonnierResponse(Long id, String libelle, LocalDate dateDebut, LocalDate dateFin,
                                      BigDecimal coefficient, List<CategorieResponse> categories) {
}
