package tn.isims.location.dto.response;

import java.math.BigDecimal;

public record LigneOptionResponse(Long optionId, String libelle, Integer quantite, BigDecimal prixUnitaire,
                                  BigDecimal total) {
}
