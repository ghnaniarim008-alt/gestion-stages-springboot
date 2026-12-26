package tn.iit.gestion_stages.service;

import java.util.List;
import tn.iit.gestion_stages.entity.Encadrant;

public interface EncadrantService {
    Encadrant ajouter(Encadrant encadrant);
    List<Encadrant> lister();
    Encadrant trouverParId(Long id);
    Encadrant modifier(Long id, Encadrant nouvellesInfos);
    void supprimer(Long id);
}