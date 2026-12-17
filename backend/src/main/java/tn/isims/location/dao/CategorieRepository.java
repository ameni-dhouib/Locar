package tn.isims.location.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.isims.location.entities.Categorie;

import java.util.Optional;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
    Optional<Categorie> findByLibelleIgnoreCase(String libelle);
}
