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
import tn.iit.gestion_stages.dto.AffectationDTO;
import tn.iit.gestion_stages.dto.StagiaireDTO;
import tn.iit.gestion_stages.mapper.ApiMapper;
import tn.iit.gestion_stages.service.StagiaireService;

// API REST des stagiaires (administrateur)
@RestController
@RequestMapping("/api/stagiaires")
@RequiredArgsConstructor
public class StagiaireRestController {

    private final StagiaireService stagiaireService;

    // GET /api/stagiaires : la liste (200)
    @GetMapping
    public List<StagiaireDTO> lister() {
        return stagiaireService.lister().stream().map(ApiMapper::versDTO).toList();
    }

    // GET /api/stagiaires/3 : un seul élément (200, ou 404 s'il n'existe pas)
    @GetMapping("/{id}")
    public StagiaireDTO trouver(@PathVariable("id") Long id) {
        return ApiMapper.versDTO(stagiaireService.trouverParId(id));
    }

    // POST /api/stagiaires : création (201)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StagiaireDTO ajouter(@Valid @RequestBody StagiaireDTO dto) {
        return ApiMapper.versDTO(stagiaireService.ajouter(ApiMapper.versEntite(dto)));
    }

    // PUT /api/stagiaires/3 : modification (200)
    @PutMapping("/{id}")
    public StagiaireDTO modifier(@PathVariable("id") Long id, @Valid @RequestBody StagiaireDTO dto) {
        return ApiMapper.versDTO(stagiaireService.modifier(id, ApiMapper.versEntite(dto)));
    }

    // DELETE /api/stagiaires/3 : suppression (204, ou 409 si une règle métier l'interdit)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        stagiaireService.supprimer(id);
    }

    // PUT /api/stagiaires/3/encadrant : affecte un encadrant au stagiaire
    @PutMapping("/{id}/encadrant")
    public StagiaireDTO affecterEncadrant(@PathVariable("id") Long id, @Valid @RequestBody AffectationDTO dto) {
        return ApiMapper.versDTO(stagiaireService.affecterEncadrant(id, dto.encadrantId()));
    }
}
