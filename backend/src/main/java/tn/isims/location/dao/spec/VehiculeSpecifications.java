package tn.isims.location.dao.spec;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import tn.isims.location.dto.request.VehiculeCriteria;
import tn.isims.location.entities.Vehicule;

import java.util.ArrayList;
import java.util.List;

public final class VehiculeSpecifications {
    private VehiculeSpecifications() {
    }

    public static Specification<Vehicule> avecCriteres(VehiculeCriteria c) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.isFalse(root.get("supprime")));
            if (c != null) {
                if (c.q() != null && !c.q().isBlank()) {
                    String like = "%" + c.q().toLowerCase() + "%";
                    p.add(cb.or(cb.like(cb.lower(root.get("immatriculation")), like),
                            cb.like(cb.lower(root.get("marque")), like),
                            cb.like(cb.lower(root.get("modele")), like)));
                }
                if (c.agenceId() != null) p.add(cb.equal(root.get("agence").get("id"), c.agenceId()));
                if (c.categorieId() != null) p.add(cb.equal(root.get("categorie").get("id"), c.categorieId()));
                if (c.statut() != null) p.add(cb.equal(root.get("statut"), c.statut()));
                if (c.carburant() != null) p.add(cb.equal(root.get("carburant"), c.carburant()));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}
