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
import tn.iit.gestion_stages.dto.AvancementDTO;
import tn.iit.gestion_stages.dto.LivrableDTO;
import tn.iit.gestion_stages.dto.StageDTO;
import tn.iit.gestion_stages.mapper.ApiMapper;
import tn.iit.gestion_stages.service.LivrableService;
import tn.iit.gestion_stages.service.StageService;
import tn.iit.gestion_stages.service.StagiaireService;

// API REST de l'étudiant stagiaire : son stage, son avancement, ses livrables
@RestController
@RequestMapping("/api/stagiaires/{stagiaireId}")
@RequiredArgsConstructor
public class EspaceStagiaireRestController {

    private final StagiaireService stagiaireService;
    private final StageService stageService;
    private final LivrableService livrableService;

    @GetMapping("/stage")
    public StageDTO monStage(@PathVariable("stagiaireId") Long stagiaireId) {
        return ApiMapper.versDTO(stageService.trouverParStagiaire(stagiaireId));
    }

    // Déclare l'avancement du stage, en pourcentage
    @PutMapping("/avancement")
    public StageDTO declarerAvancement(@PathVariable("stagiaireId") Long stagiaireId,
                                       @Valid @RequestBody AvancementDTO dto) {
        return ApiMapper.versDTO(stageService.declarerAvancement(stagiaireId, dto.avancement()));
    }

    @GetMapping("/livrables")
    public List<LivrableDTO> listerLivrables(@PathVariable("stagiaireId") Long stagiaireId) {
        stagiaireService.trouverParId(stagiaireId);
        return livrableService.listerParStagiaire(stagiaireId).stream().map(ApiMapper::versDTO).toList();
    }

    @PostMapping("/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDTO deposerLivrable(@PathVariable("stagiaireId") Long stagiaireId,
                                       @Valid @RequestBody LivrableDTO dto) {
        return ApiMapper.versDTO(livrableService.deposer(ApiMapper.versEntite(dto), stagiaireId));
    }
}
