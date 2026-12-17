package tn.isims.location.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Détail jour par jour du calcul (coefficient saisonnier appliqué). */
public record DetailJourResponse(LocalDate jour, BigDecimal coefficient, BigDecimal prix) {
}
