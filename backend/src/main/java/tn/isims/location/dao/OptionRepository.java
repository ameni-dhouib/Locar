package tn.isims.location.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.isims.location.entities.Option;

public interface OptionRepository extends JpaRepository<Option, Long> {
}
