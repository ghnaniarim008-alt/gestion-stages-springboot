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
import tn.iit.gestion_stages.dto.EntrepriseDTO;
import tn.iit.gestion_stages.mapper.ApiMapper;
import tn.iit.gestion_stages.service.EntrepriseService;

// API REST des entreprises d'accueil (administrateur)
@RestController
@RequestMapping("/api/entreprises")
@RequiredArgsConstructor
public class EntrepriseRestController {

    private final EntrepriseService entrepriseService;

    // GET /api/entreprises : la liste (200)
    @GetMapping
    public List<EntrepriseDTO> lister() {
        return entrepriseService.lister().stream().map(ApiMapper::versDTO).toList();
    }

    // GET /api/entreprises/3 : un seul élément (200, ou 404 s'il n'existe pas)
    @GetMapping("/{id}")
    public EntrepriseDTO trouver(@PathVariable("id") Long id) {
        return ApiMapper.versDTO(entrepriseService.trouverParId(id));
    }

    // POST /api/entreprises : création (201)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDTO ajouter(@Valid @RequestBody EntrepriseDTO dto) {
        return ApiMapper.versDTO(entrepriseService.ajouter(ApiMapper.versEntite(dto)));
    }

    // PUT /api/entreprises/3 : modification (200)
    @PutMapping("/{id}")
    public EntrepriseDTO modifier(@PathVariable("id") Long id, @Valid @RequestBody EntrepriseDTO dto) {
        return ApiMapper.versDTO(entrepriseService.modifier(id, ApiMapper.versEntite(dto)));
    }

    // DELETE /api/entreprises/3 : suppression (204, ou 409 si une règle métier l'interdit)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        entrepriseService.supprimer(id);
    }
}
