package tn.iit.gestion_stages.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.Encadrant;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.repository.EncadrantRepository;
import tn.iit.gestion_stages.repository.StagiaireRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class EncadrantServiceImpl implements EncadrantService {

    private final EncadrantRepository encadrantRepository;
    private final StagiaireRepository stagiaireRepository;
    private final UtilisateurService utilisateurService;

    @Override
    public Encadrant ajouter(Encadrant encadrant) {
        // Règle : deux encadrants ne peuvent pas avoir le même email
        if (encadrantRepository.existsByEmail(encadrant.getEmail())) {
            throw new RegleMetierException("Cet email existe déjà");
        }
        try {
            // Flush : la base vérifie l'unicité tout de suite
            return encadrantRepository.saveAndFlush(encadrant);
        } catch (DataIntegrityViolationException e) {
            // Deux demandes simultanées : la base a refusé le doublon
            throw Doublon.traduire(e, "Cet email existe déjà");
        }
    }

    @Override
    public List<Encadrant> lister() {
        return encadrantRepository.findAll();
    }

    @Override
    public Encadrant trouverParId(Long id) {
        // Trouvé → je le renvoie. Pas trouvé → erreur claire
        return encadrantRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Encadrant introuvable"));
    }

    @Override
    public Encadrant modifier(Long id, Encadrant nouvellesInfos) {
        // 1. Je cherche l'encadrant à modifier
        Encadrant encadrant = trouverParId(id);

        // 2. Règle : l'email ne doit pas appartenir à un AUTRE encadrant
        if (encadrantRepository.existsByEmailAndIdNot(nouvellesInfos.getEmail(), id)) {
            throw new RegleMetierException("Cet email existe déjà");
        }

        // 3. Je remplace les anciennes valeurs
        utilisateurService.changerEmail(encadrant, nouvellesInfos.getEmail());
        encadrant.setNom(nouvellesInfos.getNom());
        encadrant.setPrenom(nouvellesInfos.getPrenom());
        encadrant.setEmail(nouvellesInfos.getEmail());
        encadrant.setSpecialite(nouvellesInfos.getSpecialite());

        // 4. J'enregistre
        try {
            // Flush : la base vérifie l'unicité tout de suite
            return encadrantRepository.saveAndFlush(encadrant);
        } catch (DataIntegrityViolationException e) {
            // Deux demandes simultanées : la base a refusé le doublon
            throw Doublon.traduire(e, "Cet email existe déjà");
        }
    }

    @Override
    public void supprimer(Long id) {
        Encadrant encadrant = trouverParId(id);

        // Règle : interdit s'il suit encore des stagiaires
        if (!stagiaireRepository.findByEncadrantId(id).isEmpty()) {
            throw new RegleMetierException("Cet encadrant suit encore des stagiaires");
        }
        utilisateurService.supprimerCompte(encadrant);
        encadrantRepository.delete(encadrant);
    }
}