package tn.isims.location.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.isims.location.entities.Maintenance;

import java.time.LocalDate;
import java.util.List;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {

    List<Maintenance> findByVehiculeIdOrderByDateDebutDesc(Long vehiculeId);

    @Override
    @EntityGraph(attributePaths = "vehicule")
    Page<Maintenance> findAll(Pageable pageable);

    /** R1 : maintenance chevauchant la période (dateFin null = en cours). */
    @Query("""
            select count(m) from Maintenance m where m.vehicule.id = :vehiculeId
              and m.dateDebut <= :fin and (m.dateFin is null or m.dateFin >= :debut)
            """)
    long countChevauchements(@Param("vehiculeId") Long vehiculeId,
                             @Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    @Query("""
            select m from Maintenance m join fetch m.vehicule v
            where m.dateDebut <= :au and (m.dateFin is null or m.dateFin >= :du)
              and (:agenceId is null or v.agence.id = :agenceId)
            """)
    List<Maintenance> findPourPlanning(@Param("du") LocalDate du, @Param("au") LocalDate au,
                                       @Param("agenceId") Long agenceId);

    @Query("select month(m.dateDebut), coalesce(sum(m.cout), 0) from Maintenance m where year(m.dateDebut) = :annee group by month(m.dateDebut)")
    List<Object[]> coutParMois(@Param("annee") int annee);

    @Query("select m.type, count(m) from Maintenance m group by m.type")
    List<Object[]> countParType();
}
