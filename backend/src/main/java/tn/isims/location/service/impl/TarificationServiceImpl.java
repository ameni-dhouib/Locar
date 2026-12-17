package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.config.MetierProperties;
import tn.isims.location.dao.TarifSaisonnierRepository;
import tn.isims.location.dto.response.DetailJourResponse;
import tn.isims.location.dto.response.LigneOptionResponse;
import tn.isims.location.dto.response.SimulationResponse;
import tn.isims.location.entities.Categorie;
import tn.isims.location.entities.TarifSaisonnier;
import tn.isims.location.service.interfaces.OptionQuantite;
import tn.isims.location.service.interfaces.TarificationService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * R4 - prix de base = tarif journalier × coefficient saisonnier, calculé jour par jour
 * (la période peut chevaucher plusieurs saisons), + coût des options (prix/jour × quantité × jours).
 * Remise de 10 % à partir de 7 jours, de 15 % à partir de 15 jours (appliquée au sous-total).
 * Si plusieurs tarifs saisonniers couvrent le même jour, le plus récent (date de début la plus tardive) s'applique.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TarificationServiceImpl implements TarificationService {
    public static final BigDecimal REMISE_7_JOURS = new BigDecimal("0.10");
    public static final BigDecimal REMISE_15_JOURS = new BigDecimal("0.15");

    private final TarifSaisonnierRepository tarifRepository;
    private final MetierProperties metier;

    @Override
    public SimulationResponse calculer(Categorie categorie, LocalDateTime debut, LocalDateTime fin,
                                       List<OptionQuantite> options) {
        long nbJours = DureeUtils.nbJours(debut, fin);
        LocalDate premierJour = debut.toLocalDate();
        LocalDate dernierJour = premierJour.plusDays(nbJours - 1);
        List<TarifSaisonnier> tarifs = tarifRepository.findApplicables(categorie.getId(), premierJour, dernierJour);

        BigDecimal prixJournalier = categorie.getPrixJournalier();
        BigDecimal prixLocation = BigDecimal.ZERO;
        List<DetailJourResponse> details = new ArrayList<>();
        for (int i = 0; i < nbJours; i++) {
            LocalDate jour = premierJour.plusDays(i);
            BigDecimal coef = tarifs.stream().filter(t -> t.couvre(jour))
                    .max(Comparator.comparing(TarifSaisonnier::getDateDebut))
                    .map(TarifSaisonnier::getCoefficient).orElse(BigDecimal.ONE);
            BigDecimal prixJour = prixJournalier.multiply(coef).setScale(2, RoundingMode.HALF_UP);
            prixLocation = prixLocation.add(prixJour);
            details.add(new DetailJourResponse(jour, coef, prixJour));
        }

        List<LigneOptionResponse> lignes = new ArrayList<>();
        BigDecimal coutOptions = BigDecimal.ZERO;
        if (options != null) {
            for (OptionQuantite oq : options) {
                BigDecimal total = oq.option().getPrixParJour()
                        .multiply(BigDecimal.valueOf(oq.quantite()))
                        .multiply(BigDecimal.valueOf(nbJours)).setScale(2, RoundingMode.HALF_UP);
                coutOptions = coutOptions.add(total);
                lignes.add(new LigneOptionResponse(oq.option().getId(), oq.option().getLibelle(),
                        oq.quantite(), oq.option().getPrixParJour(), total));
            }
        }

        BigDecimal sousTotal = prixLocation.add(coutOptions);
        BigDecimal taux = tauxRemise(nbJours);
        BigDecimal remise = sousTotal.multiply(taux).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = sousTotal.subtract(remise);
        BigDecimal acompte = total.multiply(metier.tauxAcompte()).setScale(2, RoundingMode.HALF_UP);
        return new SimulationResponse(nbJours, prixJournalier, prixLocation, coutOptions, sousTotal, taux, remise,
                total, acompte, categorie.getCaution(), lignes, details);
    }

    public static BigDecimal tauxRemise(long nbJours) {
        if (nbJours >= 15) return REMISE_15_JOURS;
        if (nbJours >= 7) return REMISE_7_JOURS;
        return BigDecimal.ZERO;
    }
}
