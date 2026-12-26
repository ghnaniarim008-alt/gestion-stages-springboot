package tn.iit.gestion_stages.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.Reunion;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.repository.ReunionRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class ReunionServiceImpl implements ReunionService {

    private final ReunionRepository reunionRepository;
    private final StageService stageService;

    @Override
    public Reunion planifier(Reunion reunion, Long stageId, Long encadrantId) {
        reunion.setStage(stageService.trouverPourEncadrant(stageId, encadrantId));
        return reunionRepository.save(reunion);
    }

    @Override
    public List<Reunion> listerParStage(Long stageId) {
        return reunionRepository.findByStageId(stageId);
    }

    @Override
    public Reunion modifier(Long id, Reunion nouvellesInfos, Long encadrantId) {
        Reunion reunion = trouverPourEncadrant(id, encadrantId);
        reunion.setDateHeure(nouvellesInfos.getDateHeure());
        reunion.setLieu(nouvellesInfos.getLieu());
        reunion.setCompteRendu(nouvellesInfos.getCompteRendu());
        return reunionRepository.save(reunion);
    }

    @Override
    public void supprimer(Long id, Long encadrantId) {
        reunionRepository.delete(trouverPourEncadrant(id, encadrantId));
    }

    // Cherche la réunion et vérifie que c'est le bon encadrant
    private Reunion trouverPourEncadrant(Long id, Long encadrantId) {
        Reunion reunion = reunionRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Réunion introuvable"));
        stageService.trouverPourEncadrant(reunion.getStage().getId(), encadrantId);
        return reunion;
    }
}