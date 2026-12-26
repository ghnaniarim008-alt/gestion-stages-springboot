package tn.iit.gestion_stages.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.Etape;
import tn.iit.gestion_stages.entity.StatutEtape;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.repository.EtapeRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class EtapeServiceImpl implements EtapeService {

    private final EtapeRepository etapeRepository;
    private final StageService stageService;

    @Override
    public Etape ajouter(Etape etape, Long stageId, Long encadrantId) {
        etape.setStage(stageService.trouverPourEncadrant(stageId, encadrantId));
        return etapeRepository.save(etape);
    }

    @Override
    public List<Etape> listerParStage(Long stageId) {
        return etapeRepository.findByStageId(stageId);
    }

    @Override
    public Etape valider(Long etapeId, Long encadrantId) {
        Etape etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new RegleMetierException("Etape introuvable"));

        // Règle : seulement l'encadrant de ce stage (sinon, erreur)
        stageService.trouverPourEncadrant(etape.getStage().getId(), encadrantId);

        // Règle : on ne valide pas deux fois
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new RegleMetierException("Cette étape est déjà validée");
        }
        etape.setStatut(StatutEtape.VALIDEE);
        return etapeRepository.save(etape);
    }
}