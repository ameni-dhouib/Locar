package tn.isims.location.dao.spec;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import tn.isims.location.dto.request.ReservationCriteria;
import tn.isims.location.entities.Reservation;

import java.util.ArrayList;
import java.util.List;

/** Recherche multicritère des réservations (client, véhicule, statut, intervalle de dates, agence). */
public final class ReservationSpecifications {
    private ReservationSpecifications() {
    }

    public static Specification<Reservation> avecCriteres(ReservationCriteria c) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (c == null) return cb.conjunction();
            if (c.clientId() != null) p.add(cb.equal(root.get("client").get("id"), c.clientId()));
            if (c.vehiculeId() != null) p.add(cb.equal(root.get("vehicule").get("id"), c.vehiculeId()));
            if (c.statut() != null) p.add(cb.equal(root.get("statut"), c.statut()));
            // réservations qui chevauchent l'intervalle [du, au]
            if (c.du() != null) p.add(cb.greaterThanOrEqualTo(root.get("dateFin"), c.du().atStartOfDay()));
            if (c.au() != null) p.add(cb.lessThan(root.get("dateDebut"), c.au().plusDays(1).atStartOfDay()));
            if (c.agenceId() != null) {
                p.add(cb.or(cb.equal(root.get("agenceDepart").get("id"), c.agenceId()),
                        cb.equal(root.get("agenceRetour").get("id"), c.agenceId())));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}
