package tn.iit.gestion_stages.service;

import java.util.List;
import tn.iit.gestion_stages.entity.Entreprise;

public interface EntrepriseService {
    Entreprise ajouter(Entreprise entreprise);
    List<Entreprise> lister();
    Entreprise trouverParId(Long id);
    Entreprise modifier(Long id, Entreprise nouvellesInfos);
    void supprimer(Long id);
}