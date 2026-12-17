package tn.isims.location.dto.response;

import java.math.BigDecimal;
import java.util.List;

/** R4 : détail du calcul du prix. */
public record SimulationResponse(long nbJours,
                                 BigDecimal prixJournalier,
                                 BigDecimal prixLocation,
                                 BigDecimal coutOptions,
                                 BigDecimal sousTotal,
                                 BigDecimal tauxRemise,
                                 BigDecimal remise,
                                 BigDecimal total,
                                 BigDecimal acompte,
                                 BigDecimal caution,
                                 List<LigneOptionResponse> options,
                                 List<DetailJourResponse> detailJours) {
}
