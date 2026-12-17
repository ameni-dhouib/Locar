package tn.isims.location.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.isims.location.entities.Paiement;
import tn.isims.location.entities.enums.TypePaiement;

import java.math.BigDecimal;
import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    List<Paiement> findByReservationIdOrderByDatePaiement(Long reservationId);

    @EntityGraph(attributePaths = "reservation")
    List<Paiement> findByReservationClientIdOrderByDatePaiementDesc(Long clientId);

    @Override
    @EntityGraph(attributePaths = "reservation")
    Page<Paiement> findAll(Pageable pageable);

    @Query("select coalesce(sum(p.montant), 0) from Paiement p where p.reservation.id = :reservationId and p.type = :type")
    BigDecimal sommeParType(@Param("reservationId") Long reservationId, @Param("type") TypePaiement type);

    /** Chiffre d'affaires mensuel : encaissements - remboursements (hors cautions). */
    @Query("""
            select month(p.datePaiement), sum(case when p.type = tn.isims.location.entities.enums.TypePaiement.REMBOURSEMENT
                                                then -p.montant else p.montant end)
            from Paiement p where year(p.datePaiement) = :annee
              and p.type <> tn.isims.location.entities.enums.TypePaiement.CAUTION
            group by month(p.datePaiement)
            """)
    List<Object[]> chiffreAffairesParMois(@Param("annee") int annee);
}
