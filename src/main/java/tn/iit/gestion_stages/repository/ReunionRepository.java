package tn.iit.gestion_stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestion_stages.entity.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {

    List<Reunion> findByStageId(Long stageId);
}