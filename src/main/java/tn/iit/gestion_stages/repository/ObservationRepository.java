package tn.iit.gestion_stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestion_stages.entity.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    List<Observation> findByStageId(Long stageId);
}