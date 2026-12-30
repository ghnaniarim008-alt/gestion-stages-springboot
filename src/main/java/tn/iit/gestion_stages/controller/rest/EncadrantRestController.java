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
import tn.iit.gestion_stages.dto.EncadrantDTO;
import tn.iit.gestion_stages.mapper.ApiMapper;
import tn.iit.gestion_stages.service.EncadrantService;

// API REST des encadrants (administrateur)
@RestController
@RequestMapping("/api/encadrants")
@RequiredArgsConstructor
public class EncadrantRestController {

    private final EncadrantService encadrantService;

    // GET /api/encadrants : la liste (200)
    @GetMapping
    public List<EncadrantDTO> lister() {
        return encadrantService.lister().stream().map(ApiMapper::versDTO).toList();
    }

    // GET /api/encadrants/3 : un seul élément (200, ou 404 s'il n'existe pas)
    @GetMapping("/{id}")
    public EncadrantDTO trouver(@PathVariable("id") Long id) {
        return ApiMapper.versDTO(encadrantService.trouverParId(id));
    }

    // POST /api/encadrants : création (201)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EncadrantDTO ajouter(@Valid @RequestBody EncadrantDTO dto) {
        return ApiMapper.versDTO(encadrantService.ajouter(ApiMapper.versEntite(dto)));
    }

    // PUT /api/encadrants/3 : modification (200)
    @PutMapping("/{id}")
    public EncadrantDTO modifier(@PathVariable("id") Long id, @Valid @RequestBody EncadrantDTO dto) {
        return ApiMapper.versDTO(encadrantService.modifier(id, ApiMapper.versEntite(dto)));
    }

    // DELETE /api/encadrants/3 : suppression (204, ou 409 si une règle métier l'interdit)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        encadrantService.supprimer(id);
    }
}
