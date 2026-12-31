package tn.iit.gestion_stages.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.Stagiaire;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.repository.LivrableRepository;
import tn.iit.gestion_stages.repository.StageRepository;
import tn.iit.gestion_stages.repository.StagiaireRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class StagiaireServiceImpl implements StagiaireService {

    private final StagiaireRepository stagiaireRepository;
    private final StageRepository stageRepository;
    private final LivrableRepository livrableRepository;
    private final EncadrantService encadrantService;
    private final UtilisateurService utilisateurService;

    @Override
    public Stagiaire ajouter(Stagiaire stagiaire) {
        // Règle : deux stagiaires ne peuvent pas avoir le même email
        if (stagiaireRepository.existsByEmail(stagiaire.getEmail())) {
            throw new RegleMetierException("Cet email existe déjà");
        }
        try {
            // Flush : la base vérifie l'unicité tout de suite
            return stagiaireRepository.saveAndFlush(stagiaire);
        } catch (DataIntegrityViolationException e) {
            // Deux demandes simultanées : la base a refusé le doublon
            throw Doublon.traduire(e, "Cet email existe déjà");
        }
    }

    @Override
    public List<Stagiaire> lister() {
        return stagiaireRepository.findAll();
    }

    @Override
    public List<Stagiaire> listerParEncadrant(Long encadrantId) {
        return stagiaireRepository.findByEncadrantId(encadrantId);
    }

    @Override
    public Stagiaire trouverParId(Long id) {
        return stagiaireRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Stagiaire introuvable"));
    }

    @Override
    public Stagiaire modifier(Long id, Stagiaire nouvellesInfos) {
        Stagiaire stagiaire = trouverParId(id);

        // Règle : l'email ne doit pas appartenir à un AUTRE stagiaire
        if (stagiaireRepository.existsByEmailAndIdNot(nouvellesInfos.getEmail(), id)) {
            throw new RegleMetierException("Cet email existe déjà");
        }
        utilisateurService.changerEmail(stagiaire, nouvellesInfos.getEmail());
        stagiaire.setNom(nouvellesInfos.getNom());
        stagiaire.setPrenom(nouvellesInfos.getPrenom());
        stagiaire.setEmail(nouvellesInfos.getEmail());
        stagiaire.setClasse(nouvellesInfos.getClasse());
        try {
            // Flush : la base vérifie l'unicité tout de suite
            return stagiaireRepository.saveAndFlush(stagiaire);
        } catch (DataIntegrityViolationException e) {
            // Deux demandes simultanées : la base a refusé le doublon
            throw Doublon.traduire(e, "Cet email existe déjà");
        }
    }

    @Override
    public Stagiaire affecterEncadrant(Long stagiaireId, Long encadrantId) {
        // Si l'un des deux n'existe pas, trouverParId lance l'erreur
        Stagiaire stagiaire = trouverParId(stagiaireId);
        stagiaire.setEncadrant(encadrantService.trouverParId(encadrantId));
        return stagiaireRepository.save(stagiaire);
    }

    @Override
    public void supprimer(Long id) {
        Stagiaire stagiaire = trouverParId(id);

        // Règle : interdit s'il a un stage ou des livrables
        if (stageRepository.findByStagiaireId(id).isPresent()) {
            throw new RegleMetierException("Ce stagiaire a un stage");
        }
        if (!livrableRepository.findByStagiaireId(id).isEmpty()) {
            throw new RegleMetierException("Ce stagiaire a déposé des livrables");
        }
        utilisateurService.supprimerCompte(stagiaire);
        stagiaireRepository.delete(stagiaire);
    }
}