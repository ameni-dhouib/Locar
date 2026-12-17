package tn.isims.location.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.isims.location.entities.Contrat;

import java.util.Optional;

public interface ContratRepository extends JpaRepository<Contrat, Long> {

    @EntityGraph(attributePaths = {"reservation", "reservation.client", "reservation.vehicule",
            "reservation.vehicule.categorie", "reservation.vehicule.agence",
            "reservation.agenceDepart", "reservation.agenceRetour"})
    Optional<Contrat> findDetailById(Long id);

    Optional<Contrat> findByReservationId(Long reservationId);

    boolean existsByReservationId(Long reservationId);

    @EntityGraph(attributePaths = {"reservation", "reservation.client", "reservation.vehicule",
            "reservation.agenceDepart", "reservation.agenceRetour"})
    @Query("""
            select c from Contrat c where (:agenceId is null or c.reservation.agenceDepart.id = :agenceId
                 or c.reservation.agenceRetour.id = :agenceId)
              and (:clientId is null or c.reservation.client.id = :clientId)
            """)
    Page<Contrat> rechercher(@Param("agenceId") Long agenceId, @Param("clientId") Long clientId, Pageable pageable);

    @Query("select c.reservation.id from Contrat c where c.id = :id")
    Optional<Long> findReservationId(@Param("id") Long id);
}
