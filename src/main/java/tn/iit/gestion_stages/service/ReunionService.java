package tn.iit.gestion_stages.service;

import java.util.List;
import tn.iit.gestion_stages.entity.Reunion;

public interface ReunionService {
    Reunion planifier(Reunion reunion, Long stageId, Long encadrantId);
    List<Reunion> listerParStage(Long stageId);
    Reunion modifier(Long id, Reunion nouvellesInfos, Long encadrantId);
    void supprimer(Long id, Long encadrantId);
}