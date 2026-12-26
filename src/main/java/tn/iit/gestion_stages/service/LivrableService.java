package tn.iit.gestion_stages.service;

import java.util.List;
import tn.iit.gestion_stages.entity.Livrable;

public interface LivrableService {
    Livrable deposer(Livrable livrable, Long stagiaireId);
    List<Livrable> listerParStagiaire(Long stagiaireId);
}