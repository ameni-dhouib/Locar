package tn.isims.location.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.isims.location.entities.Agence;

public interface AgenceRepository extends JpaRepository<Agence, Long> {
}
