package tn.iit.gestion_stages.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.Observation;
import tn.iit.gestion_stages.repository.ObservationRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observationRepository;
    private final StageService stageService;

    @Override
    public Observation ajouter(Observation observation, Long stageId, Long encadrantId) {
        observation.setStage(stageService.trouverPourEncadrant(stageId, encadrantId));
        return observationRepository.save(observation);
    }

    @Override
    public List<Observation> listerParStage(Long stageId) {
        return observationRepository.findByStageId(stageId);
    }
}