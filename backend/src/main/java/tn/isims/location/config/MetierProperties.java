package tn.isims.location.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/** Paramètres des règles métier (application.properties, préfixe app.metier). */
@ConfigurationProperties(prefix = "app.metier")
public record MetierProperties(BigDecimal fraisTransfert,
                               int kmInclusParJour,
                               BigDecimal prixKmSupplementaire,
                               BigDecimal coefPenaliteRetard,
                               int seuilRevisionKm,
                               BigDecimal tauxAcompte) {
}
