package tn.isims.location.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.isims.location.entities.Role;
import tn.isims.location.entities.enums.RoleName;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByNom(RoleName nom);
}
