package tn.iit.gestion_stages.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.Encadrant;
import tn.iit.gestion_stages.entity.Stage;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.repository.StageRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class StageServiceImpl implements StageService {

    private final StageRepository stageRepository;
    private final StagiaireService stagiaireService;
    private final EntrepriseService entrepriseService;

    @Override
    public Stage ajouter(Stage stage, Long stagiaireId, Long entrepriseId) {
        verifierDates(stage);

        // Règle : un stagiaire a un seul stage
        if (stageRepository.findByStagiaireId(stagiaireId).isPresent()) {
            throw new RegleMetierException("Ce stagiaire a déjà un stage");
        }
        stage.setStagiaire(stagiaireService.trouverParId(stagiaireId));
        stage.setEntreprise(entrepriseService.trouverParId(entrepriseId));
        try {
            // Flush : la base vérifie l'unicité tout de suite
            return stageRepository.saveAndFlush(stage);
        } catch (DataIntegrityViolationException e) {
            // Deux demandes simultanées : la base a refusé le doublon
            throw Doublon.traduire(e, "Ce stagiaire a déjà un stage");
        }
    }

    @Override
    public List<Stage> lister() {
        return stageRepository.findAll();
    }

    @Override
    public List<Stage> listerParEncadrant(Long encadrantId) {
        return stageRepository.findByStagiaireEncadrantId(encadrantId);
    }

    @Override
    public Stage trouverParId(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Stage introuvable"));
    }

    @Override
    public Stage trouverParStagiaire(Long stagiaireId) {
        return stageRepository.findByStagiaireId(stagiaireId)
                .orElseThrow(() -> new RegleMetierException("Ce stagiaire n'a pas de stage"));
    }

    @Override
    public Stage trouverPourEncadrant(Long stageId, Long encadrantId) {
        Stage stage = trouverParId(stageId);
        Encadrant encadrant = stage.getStagiaire().getEncadrant();

        // Règle : un encadrant agit seulement sur les stages de ses stagiaires
        if (encadrant == null || !encadrant.getId().equals(encadrantId)) {
            throw new RegleMetierException("Vous n'encadrez pas ce stage");
        }
        return stage;
    }

    @Override
    public Stage modifier(Long id, Stage nouvellesInfos) {
        verifierDates(nouvellesInfos);
        Stage stage = trouverParId(id);
        stage.setSujet(nouvellesInfos.getSujet());
        stage.setDateDebut(nouvellesInfos.getDateDebut());
        stage.setDateFin(nouvellesInfos.getDateFin());
        return stageRepository.save(stage);
    }

    @Override
    public Stage declarerAvancement(Long stagiaireId, int pourcentage) {
        return enregistrerAvancement(trouverParStagiaire(stagiaireId), pourcentage);
    }

    @Override
    public Stage modifierAvancement(Long stageId, Long encadrantId, int pourcentage) {
        // Règle : seulement l'encadrant de ce stage (sinon, erreur)
        return enregistrerAvancement(trouverPourEncadrant(stageId, encadrantId), pourcentage);
    }

    // La même règle pour l'étudiant et pour l'encadrant
    private Stage enregistrerAvancement(Stage stage, int pourcentage) {
        // Règle : entre 0 et 100
        if (pourcentage < 0 || pourcentage > 100) {
            throw new RegleMetierException("L'avancement doit être entre 0 et 100");
        }
        stage.setAvancement(pourcentage);
        return stageRepository.save(stage);
    }

    // Méthode privée : utilisée seulement dans cette classe
    private void verifierDates(Stage stage) {
        if (stage.getDateDebut() == null || stage.getDateFin() == null) {
            throw new RegleMetierException("Les deux dates sont obligatoires");
        }
        if (!stage.getDateFin().isAfter(stage.getDateDebut())) {
            throw new RegleMetierException("La date de fin doit être après la date de début");
        }
    }
@Override
public long compterStages() {
    return stageRepository.count();
}

@Override
public long compterStagesTermines() {
    return stageRepository.countByAvancement(100);
}

@Override
public double calculerAvancementMoyen() {
    List<Stage> stages = stageRepository.findAll();
    if (stages.isEmpty()) {
        return 0;
    }
    int somme = 0;
    for (Stage stage : stages) {
        somme = somme + stage.getAvancement();
    }
    return (double) somme / stages.size();
}
}