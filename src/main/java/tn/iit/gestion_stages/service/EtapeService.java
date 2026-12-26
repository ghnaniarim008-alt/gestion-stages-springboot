package tn.iit.gestion_stages.service;

import java.util.List;
import tn.iit.gestion_stages.entity.Etape;

public interface EtapeService {
    Etape ajouter(Etape etape, Long stageId, Long encadrantId);
    List<Etape> listerParStage(Long stageId);
    Etape valider(Long etapeId, Long encadrantId);
}