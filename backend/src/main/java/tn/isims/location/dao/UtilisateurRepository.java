package tn.isims.location.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.isims.location.entities.Utilisateur;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
