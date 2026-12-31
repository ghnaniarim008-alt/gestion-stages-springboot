package tn.iit.gestion_stages.service;

import java.util.List;
import tn.iit.gestion_stages.entity.Stage;

public interface StageService {
    Stage ajouter(Stage stage, Long stagiaireId, Long entrepriseId);
    List<Stage> lister();
    List<Stage> listerParEncadrant(Long encadrantId);
    Stage trouverParId(Long id);
    Stage trouverParStagiaire(Long stagiaireId);

    // Renvoie le stage seulement si cet encadrant suit le stagiaire
    Stage trouverPourEncadrant(Long stageId, Long encadrantId);

    Stage modifier(Long id, Stage nouvellesInfos);
    // L'étudiant déclare l'avancement de son stage
    Stage declarerAvancement(Long stagiaireId, int pourcentage);

    // L'encadrant fixe l'avancement d'un stage qu'il suit
    Stage modifierAvancement(Long stageId, Long encadrantId, int pourcentage);

    long compterStages();
    long compterStagesTermines();
    double calculerAvancementMoyen();
}