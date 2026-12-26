package tn.iit.gestion_stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestion_stages.entity.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {
}