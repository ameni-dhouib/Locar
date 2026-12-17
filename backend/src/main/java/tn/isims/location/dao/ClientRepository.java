package tn.isims.location.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.isims.location.entities.Client;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    boolean existsByNumeroPermis(String numeroPermis);

    boolean existsByNumeroPermisAndIdNot(String numeroPermis, Long id);

    Optional<Client> findByIdAndSupprimeFalse(Long id);

    Optional<Client> findByUtilisateurId(Long utilisateurId);

    @Query("""
            select c from Client c where c.supprime = false and (:q is null
              or lower(c.nom) like lower(concat('%', :q, '%'))
              or lower(c.prenom) like lower(concat('%', :q, '%'))
              or lower(c.email) like lower(concat('%', :q, '%'))
              or lower(c.numeroPermis) like lower(concat('%', :q, '%')))
            """)
    Page<Client> rechercher(@Param("q") String q, Pageable pageable);

    long countBySupprimeFalse();
}
