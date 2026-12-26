package tn.iit.gestion_stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestion_stages.entity.Etape;

public interface EtapeRepository extends JpaRepository<Etape, Long> {

    List<Etape> findByStageId(Long stageId);
    
}