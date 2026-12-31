package tn.iit.gestion_stages.controller.rest;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestion_stages.dto.AvancementDTO;
import tn.iit.gestion_stages.dto.EtapeDTO;
import tn.iit.gestion_stages.dto.ObservationDTO;
import tn.iit.gestion_stages.dto.ReunionDTO;
import tn.iit.gestion_stages.dto.StageDTO;
import tn.iit.gestion_stages.dto.StagiaireDTO;
import tn.iit.gestion_stages.mapper.ApiMapper;
import tn.iit.gestion_stages.service.EncadrantService;
import tn.iit.gestion_stages.service.EtapeService;
import tn.iit.gestion_stages.service.ObservationService;
import tn.iit.gestion_stages.service.ReunionService;
import tn.iit.gestion_stages.service.StageService;
import tn.iit.gestion_stages.service.StagiaireService;

// API REST de l'enseignant encadrant : suivi de ses stagiaires
@RestController
@RequestMapping("/api/encadrants/{encadrantId}")
@RequiredArgsConstructor
public class EspaceEncadrantRestController {

    private final EncadrantService encadrantService;
    private final StagiaireService stagiaireService;
    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;

    // Les stagiaires affectés à cet encadrant
    @GetMapping("/stagiaires")
    public List<StagiaireDTO> listerStagiaires(@PathVariable("encadrantId") Long encadrantId) {
        encadrantService.trouverParId(encadrantId);
        return stagiaireService.listerParEncadrant(encadrantId).stream().map(ApiMapper::versDTO).toList();
    }

    @GetMapping("/stages")
    public List<StageDTO> listerStages(@PathVariable("encadrantId") Long encadrantId) {
        encadrantService.trouverParId(encadrantId);
        return stageService.listerParEncadrant(encadrantId).stream().map(ApiMapper::versDTO).toList();
    }

    // Ajouts : le service vérifie que cet encadrant suit bien ce stage

    @PostMapping("/stages/{stageId}/etapes")
    @ResponseStatus(HttpStatus.CREATED)
    public EtapeDTO ajouterEtape(@PathVariable("encadrantId") Long encadrantId,
                                 @PathVariable("stageId") Long stageId,
                                 @Valid @RequestBody EtapeDTO dto) {
        return ApiMapper.versDTO(etapeService.ajouter(ApiMapper.versEntite(dto), stageId, encadrantId));
    }

    @PutMapping("/etapes/{etapeId}/validation")
    public EtapeDTO validerEtape(@PathVariable("encadrantId") Long encadrantId,
                                 @PathVariable("etapeId") Long etapeId) {
        return ApiMapper.versDTO(etapeService.valider(etapeId, encadrantId));
    }

    // L'encadrant fixe l'avancement du stage, en pourcentage
    @PutMapping("/stages/{stageId}/avancement")
    public StageDTO modifierAvancement(@PathVariable("encadrantId") Long encadrantId,
                                       @PathVariable("stageId") Long stageId,
                                       @Valid @RequestBody AvancementDTO dto) {
        return ApiMapper.versDTO(stageService.modifierAvancement(stageId, encadrantId, dto.avancement()));
    }

    @PostMapping("/stages/{stageId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDTO ajouterObservation(@PathVariable("encadrantId") Long encadrantId,
                                             @PathVariable("stageId") Long stageId,
                                             @Valid @RequestBody ObservationDTO dto) {
        return ApiMapper.versDTO(observationService.ajouter(ApiMapper.versEntite(dto), stageId, encadrantId));
    }

    @PostMapping("/stages/{stageId}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionDTO planifierReunion(@PathVariable("encadrantId") Long encadrantId,
                                       @PathVariable("stageId") Long stageId,
                                       @Valid @RequestBody ReunionDTO dto) {
        return ApiMapper.versDTO(reunionService.planifier(ApiMapper.versEntite(dto), stageId, encadrantId));
    }

    @PutMapping("/reunions/{reunionId}")
    public ReunionDTO modifierReunion(@PathVariable("encadrantId") Long encadrantId,
                                      @PathVariable("reunionId") Long reunionId,
                                      @Valid @RequestBody ReunionDTO dto) {
        return ApiMapper.versDTO(reunionService.modifier(reunionId, ApiMapper.versEntite(dto), encadrantId));
    }

    @DeleteMapping("/reunions/{reunionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerReunion(@PathVariable("encadrantId") Long encadrantId,
                                 @PathVariable("reunionId") Long reunionId) {
        reunionService.supprimer(reunionId, encadrantId);
    }
}
