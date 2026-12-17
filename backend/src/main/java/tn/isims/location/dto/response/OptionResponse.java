package tn.isims.location.dto.response;

import java.math.BigDecimal;

public record OptionResponse(Long id, String libelle, BigDecimal prixParJour) {
}
