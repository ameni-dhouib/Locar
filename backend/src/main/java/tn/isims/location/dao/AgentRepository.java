package tn.isims.location.dao;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.isims.location.entities.Agent;

import java.util.Optional;

public interface AgentRepository extends JpaRepository<Agent, Long> {
    @EntityGraph(attributePaths = "agence")
    Optional<Agent> findByUtilisateurId(Long utilisateurId);
}
