package tn.isims.location.dao;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.isims.location.entities.TarifSaisonnier;

import java.time.LocalDate;
import java.util.List;

public interface TarifSaisonnierRepository extends JpaRepository<TarifSaisonnier, Long> {

    /** Tarifs saisonniers d'une catégorie qui chevauchent la période (R4). */
    @Query("""
            select t from TarifSaisonnier t join t.categories c
            where c.id = :categorieId and t.dateDebut <= :fin and t.dateFin >= :debut
            """)
    List<TarifSaisonnier> findApplicables(@Param("categorieId") Long categorieId,
                                          @Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    @Override
    @EntityGraph(attributePaths = "categories")
    List<TarifSaisonnier> findAll();
}
