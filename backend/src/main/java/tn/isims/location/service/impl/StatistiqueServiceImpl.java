package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.*;
import tn.isims.location.dto.response.StatItem;
import tn.isims.location.dto.response.StatistiquesActiviteResponse;
import tn.isims.location.dto.response.StatistiquesFlotteResponse;
import tn.isims.location.service.interfaces.StatistiqueService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements StatistiqueService {
    private final VehiculeRepository vehiculeRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final ReservationRepository reservationRepository;
    private final PaiementRepository paiementRepository;
    private final ClientRepository clientRepository;

    /** Statistiques de flotte : ADMIN et GESTIONNAIRE_FLOTTE. */
    @Override
    public StatistiquesFlotteResponse flotte(int annee) {
        List<StatItem> parStatut = items(vehiculeRepository.countParStatut());
        long total = vehiculeRepository.countBySupprimeFalse();
        BigDecimal loues = parStatut.stream().filter(s -> s.label().equals("LOUE"))
                .map(StatItem::valeur).findFirst().orElse(BigDecimal.ZERO);
        BigDecimal taux = total == 0 ? BigDecimal.ZERO
                : loues.multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP);
        return new StatistiquesFlotteResponse(total, taux, parStatut,
                items(vehiculeRepository.countParCategorie()), items(vehiculeRepository.countParAgence()),
                items(maintenanceRepository.countParType()), parMois(maintenanceRepository.coutParMois(annee)));
    }

    /** Statistiques d'activité (chiffre d'affaires, réservations) : ADMIN uniquement. */
    @Override
    public StatistiquesActiviteResponse activite(int annee) {
        List<StatItem> ca = parMois(paiementRepository.chiffreAffairesParMois(annee));
        BigDecimal caAnnuel = ca.stream().map(StatItem::valeur).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new StatistiquesActiviteResponse(annee, caAnnuel, clientRepository.countBySupprimeFalse(), ca,
                parMois(reservationRepository.countParMois(annee)), items(reservationRepository.countParStatut()),
                items(reservationRepository.countParCategorie()), items(reservationRepository.countParAgence()));
    }

    private static List<StatItem> items(List<Object[]> rows) {
        return rows.stream().map(r -> new StatItem(String.valueOf(r[0]), toBigDecimal(r[1]))).toList();
    }

    /** 12 mois de l'année, mois sans donnée = 0. */
    private static List<StatItem> parMois(List<Object[]> rows) {
        Map<Integer, BigDecimal> m = new HashMap<>();
        rows.forEach(r -> m.put(((Number) r[0]).intValue(), toBigDecimal(r[1])));
        List<StatItem> res = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            res.add(new StatItem(Month.of(i).getDisplayName(TextStyle.SHORT, Locale.FRENCH),
                    m.getOrDefault(i, BigDecimal.ZERO)));
        }
        return res;
    }

    private static BigDecimal toBigDecimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        if (o instanceof BigDecimal b) return b;
        return new BigDecimal(o.toString());
    }
}
