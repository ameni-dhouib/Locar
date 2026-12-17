package tn.isims.location.dao;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import tn.isims.location.entities.Vehicule;
import tn.isims.location.entities.enums.Carburant;
import tn.isims.location.entities.enums.StatutReservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long>, JpaSpecificationExecutor<Vehicule> {

    /** EntityGraph : agence + catégorie chargées en une seule requête (évite le N+1). */
    @Override
    @EntityGraph("Vehicule.details")
    Page<Vehicule> findAll(Specification<Vehicule> spec, Pageable pageable);

    @EntityGraph("Vehicule.details")
    Optional<Vehicule> findDetailById(Long id);

    /** Verrou pessimiste utilisé lors de la confirmation d'une réservation (concurrence R1). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vehicule v where v.id = :id")
    Optional<Vehicule> findByIdForUpdate(@Param("id") Long id);

    boolean existsByImmatriculation(String immatriculation);

    boolean existsByImmatriculationAndIdNot(String immatriculation, Long id);

    /**
     * Véhicules disponibles (R1) : ni réservation active chevauchante, ni maintenance chevauchante.
     * JOIN FETCH agence + catégorie pour éviter le N+1.
     */
    @Query("""
            select v from Vehicule v join fetch v.agence a join fetch v.categorie c
            where v.supprime = false and v.statut <> tn.isims.location.entities.enums.StatutVehicule.HORS_SERVICE
              and (:agenceId is null or a.id = :agenceId)
              and (:categorie is null or upper(c.libelle) = upper(:categorie))
              and (:carburant is null or v.carburant = :carburant)
              and (:nbPlaces is null or v.nbPlaces >= :nbPlaces)
              and not exists (select r.id from Reservation r where r.vehicule = v and r.statut in :actifs
                              and r.dateDebut < :fin and r.dateFin > :debut)
              and not exists (select m.id from Maintenance m where m.vehicule = v
                              and m.dateDebut <= :finJour and (m.dateFin is null or m.dateFin >= :debutJour))
            order by c.prixJournalier, v.marque
            """)
    List<Vehicule> findDisponibles(@Param("agenceId") Long agenceId,
                                   @Param("categorie") String categorie,
                                   @Param("carburant") Carburant carburant,
                                   @Param("nbPlaces") Integer nbPlaces,
                                   @Param("debut") LocalDateTime debut,
                                   @Param("fin") LocalDateTime fin,
                                   @Param("debutJour") LocalDate debutJour,
                                   @Param("finJour") LocalDate finJour,
                                   @Param("actifs") Collection<StatutReservation> actifs);

    @Query("select v from Vehicule v join fetch v.agence join fetch v.categorie " +
            "where v.supprime = false and (:agenceId is null or v.agence.id = :agenceId) order by v.agence.nom, v.immatriculation")
    List<Vehicule> findPourPlanning(@Param("agenceId") Long agenceId);

    /* ---------- statistiques flotte ---------- */
    @Query("select v.statut, count(v) from Vehicule v where v.supprime = false group by v.statut")
    List<Object[]> countParStatut();

    @Query("select v.categorie.libelle, count(v) from Vehicule v where v.supprime = false group by v.categorie.libelle")
    List<Object[]> countParCategorie();

    @Query("select v.agence.nom, count(v) from Vehicule v where v.supprime = false group by v.agence.nom")
    List<Object[]> countParAgence();

    long countBySupprimeFalse();
}
