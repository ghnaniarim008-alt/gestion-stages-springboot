package tn.iit.gestion_stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestion_stages.entity.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    List<Livrable> findByStagiaireId(Long stagiaireId);
}