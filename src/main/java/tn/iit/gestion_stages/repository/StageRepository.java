package tn.iit.gestion_stages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestion_stages.entity.Stage;

public interface StageRepository extends JpaRepository<Stage, Long> {

    Optional<Stage> findByStagiaireId(Long stagiaireId);

    List<Stage> findByEntrepriseId(Long entrepriseId);

    List<Stage> findByStagiaireEncadrantId(Long encadrantId);
    long countByAvancement(int avancement);
}