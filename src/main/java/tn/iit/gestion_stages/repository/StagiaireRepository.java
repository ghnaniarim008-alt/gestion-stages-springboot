package tn.iit.gestion_stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestion_stages.entity.Stagiaire;

public interface StagiaireRepository extends JpaRepository<Stagiaire, Long> {

    boolean existsByIdAndEncadrantId(Long id, Long encadrantId);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);

    List<Stagiaire> findByEncadrantId(Long encadrantId);
}