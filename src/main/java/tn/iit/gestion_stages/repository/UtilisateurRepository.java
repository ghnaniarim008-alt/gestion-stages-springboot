package tn.iit.gestion_stages.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestion_stages.entity.Role;
import tn.iit.gestion_stages.entity.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);
    Optional<Utilisateur> findByEncadrantId(Long encadrantId);
    Optional<Utilisateur> findByStagiaireId(Long stagiaireId);
    boolean existsByRole(Role role);
}
