package tn.iit.gestion_stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestion_stages.entity.Encadrant;

public interface EncadrantRepository extends JpaRepository<Encadrant, Long> {

    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
}