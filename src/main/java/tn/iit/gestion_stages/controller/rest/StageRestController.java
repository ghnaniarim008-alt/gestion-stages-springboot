package tn.iit.gestion_stages.controller.rest;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestion_stages.dto.EtapeDTO;
import tn.iit.gestion_stages.dto.ObservationDTO;
import tn.iit.gestion_stages.dto.ReunionDTO;
import tn.iit.gestion_stages.dto.StageDTO;
import tn.iit.gestion_stages.dto.StatistiquesDTO;
import tn.iit.gestion_stages.mapper.ApiMapper;
import tn.iit.gestion_stages.service.EtapeService;
import tn.iit.gestion_stages.service.ObservationService;
import tn.iit.gestion_stages.service.ReunionService;
import tn.iit.gestion_stages.service.StageService;

// API REST des stages : gestion, statistiques et lecture du suivi
@RestController
@RequestMapping("/api/stages")
@RequiredArgsConstructor
public class StageRestController {

    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;

    @GetMapping
    public List<StageDTO> lister() {
        return stageService.lister().stream().map(ApiMapper::versDTO).toList();
    }

    @GetMapping("/{id}")
    public StageDTO trouver(@PathVariable("id") Long id) {
        return ApiMapper.versDTO(stageService.trouverParId(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StageDTO ajouter(@Valid @RequestBody StageDTO dto) {
        return ApiMapper.versDTO(
                stageService.ajouter(ApiMapper.versEntite(dto), dto.stagiaireId(), dto.entrepriseId()));
    }

    // Seuls le sujet et les dates changent (règle du service)
    @PutMapping("/{id}")
    public StageDTO modifier(@PathVariable("id") Long id, @Valid @RequestBody StageDTO dto) {
        return ApiMapper.versDTO(stageService.modifier(id, ApiMapper.versEntite(dto)));
    }

    // GET /api/stages/statistiques : total, terminés, avancement moyen
    @GetMapping("/statistiques")
    public StatistiquesDTO statistiques() {
        return new StatistiquesDTO(stageService.compterStages(), stageService.compterStagesTermines(),
                stageService.calculerAvancementMoyen());
    }

    // Le suivi d'un stage : lu par l'encadrant et par l'étudiant
    // trouverParId donne une erreur 404 si le stage n'existe pas

    @GetMapping("/{id}/etapes")
    public List<EtapeDTO> listerEtapes(@PathVariable("id") Long id) {
        stageService.trouverParId(id);
        return etapeService.listerParStage(id).stream().map(ApiMapper::versDTO).toList();
    }

    @GetMapping("/{id}/reunions")
    public List<ReunionDTO> listerReunions(@PathVariable("id") Long id) {
        stageService.trouverParId(id);
        return reunionService.listerParStage(id).stream().map(ApiMapper::versDTO).toList();
    }

    @GetMapping("/{id}/observations")
    public List<ObservationDTO> listerObservations(@PathVariable("id") Long id) {
        stageService.trouverParId(id);
        return observationService.listerParStage(id).stream().map(ApiMapper::versDTO).toList();
    }
}
