package tn.isims.location.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.isims.location.entities.Reservation;
import tn.isims.location.entities.enums.StatutReservation;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {

    /** Recherche multicritère paginée ; l'EntityGraph évite le N+1 sur client/véhicule/agences. */
    @Override
    @EntityGraph("Reservation.details")
    Page<Reservation> findAll(Specification<Reservation> spec, Pageable pageable);

    @EntityGraph("Reservation.details")
    Optional<Reservation> findDetailById(Long id);

    /** R1 : nombre de réservations actives qui chevauchent la période. */
    @Query("""
            select count(r) from Reservation r where r.vehicule.id = :vehiculeId and r.statut in :actifs
              and r.dateDebut < :fin and r.dateFin > :debut and (:exclureId is null or r.id <> :exclureId)
            """)
    long countChevauchements(@Param("vehiculeId") Long vehiculeId,
                             @Param("debut") LocalDateTime debut,
                             @Param("fin") LocalDateTime fin,
                             @Param("actifs") Collection<StatutReservation> actifs,
                             @Param("exclureId") Long exclureId);

    @EntityGraph("Reservation.details")
    List<Reservation> findByClientIdOrderByDateDebutDesc(Long clientId);

    @EntityGraph("Reservation.details")
    List<Reservation> findByStatutAndDateDebutBetweenAndRappelDepartEnvoyeFalse(
            StatutReservation statut, LocalDateTime debut, LocalDateTime fin);

    @EntityGraph("Reservation.details")
    List<Reservation> findByStatutAndDateFinBetweenAndRappelRetourEnvoyeFalse(
            StatutReservation statut, LocalDateTime debut, LocalDateTime fin);

    /** Planning (Gantt) : réservations non annulées chevauchant la fenêtre. */
    @Query("""
            select r from Reservation r join fetch r.vehicule v join fetch r.client left join fetch r.contrat
            where r.statut <> tn.isims.location.entities.enums.StatutReservation.ANNULEE
              and r.dateDebut < :au and r.dateFin > :du and (:agenceId is null or v.agence.id = :agenceId)
            """)
    List<Reservation> findPourPlanning(@Param("du") LocalDateTime du, @Param("au") LocalDateTime au,
                                       @Param("agenceId") Long agenceId);

    /** Tableau de bord agent : départs du jour. */
    @EntityGraph("Reservation.details")
    @Query("""
            select r from Reservation r where r.dateDebut >= :debut and r.dateDebut < :fin
              and r.statut in :statuts and (:agenceId is null or r.agenceDepart.id = :agenceId)
            order by r.dateDebut
            """)
    List<Reservation> findDeparts(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin,
                                  @Param("statuts") Collection<StatutReservation> statuts,
                                  @Param("agenceId") Long agenceId);

    /** Tableau de bord agent : retours du jour (ou en retard). */
    @EntityGraph("Reservation.details")
    @Query("""
            select r from Reservation r where r.dateFin < :fin and r.statut = tn.isims.location.entities.enums.StatutReservation.EN_COURS
              and (:agenceId is null or r.agenceRetour.id = :agenceId)
            order by r.dateFin
            """)
    List<Reservation> findRetours(@Param("fin") LocalDateTime fin, @Param("agenceId") Long agenceId);

    boolean existsByVehiculeId(Long vehiculeId);

    boolean existsByClientId(Long clientId);

    @Query("select r.agenceDepart.id from Reservation r where r.id = :id")
    Optional<Long> findAgenceDepartId(@Param("id") Long id);

    @Query("select r.agenceRetour.id from Reservation r where r.id = :id")
    Optional<Long> findAgenceRetourId(@Param("id") Long id);

    @Query("select r.client.id from Reservation r where r.id = :id")
    Optional<Long> findClientId(@Param("id") Long id);

    /* ---------- statistiques ---------- */
    @Query("select r.statut, count(r) from Reservation r group by r.statut")
    List<Object[]> countParStatut();

    @Query("""
            select r.vehicule.categorie.libelle, count(r) from Reservation r
            where r.statut <> tn.isims.location.entities.enums.StatutReservation.ANNULEE
            group by r.vehicule.categorie.libelle order by count(r) desc
            """)
    List<Object[]> countParCategorie();

    @Query("""
            select r.agenceDepart.nom, count(r) from Reservation r
            where r.statut <> tn.isims.location.entities.enums.StatutReservation.ANNULEE
            group by r.agenceDepart.nom
            """)
    List<Object[]> countParAgence();

    @Query("""
            select month(r.dateDebut), count(r) from Reservation r
            where year(r.dateDebut) = :annee and r.statut <> tn.isims.location.entities.enums.StatutReservation.ANNULEE
            group by month(r.dateDebut)
            """)
    List<Object[]> countParMois(@Param("annee") int annee);
}
