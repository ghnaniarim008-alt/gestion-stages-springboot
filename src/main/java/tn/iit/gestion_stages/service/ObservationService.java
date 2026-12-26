package tn.iit.gestion_stages.service;

import java.util.List;
import tn.iit.gestion_stages.entity.Observation;

public interface ObservationService {
    Observation ajouter(Observation observation, Long stageId, Long encadrantId);
    List<Observation> listerParStage(Long stageId);
}