package tn.isims.location.dto.response;

import java.math.BigDecimal;

public record CategorieResponse(Long id, String libelle, BigDecimal prixJournalier, BigDecimal caution) {
}
