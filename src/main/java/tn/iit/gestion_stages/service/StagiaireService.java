package tn.iit.gestion_stages.service;

import java.util.List;
import tn.iit.gestion_stages.entity.Stagiaire;

public interface StagiaireService {
    Stagiaire ajouter(Stagiaire stagiaire);
    List<Stagiaire> lister();
    List<Stagiaire> listerParEncadrant(Long encadrantId);
    Stagiaire trouverParId(Long id);
    Stagiaire modifier(Long id, Stagiaire nouvellesInfos);
    Stagiaire affecterEncadrant(Long stagiaireId, Long encadrantId);
    void supprimer(Long id);
}