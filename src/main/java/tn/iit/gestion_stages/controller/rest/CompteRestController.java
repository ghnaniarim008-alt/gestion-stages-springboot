package tn.iit.gestion_stages.controller.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestion_stages.dto.CompteDTO;
import tn.iit.gestion_stages.dto.MotDePasseDTO;
import tn.iit.gestion_stages.security.CompteConnecte;
import tn.iit.gestion_stages.service.EncadrantService;
import tn.iit.gestion_stages.service.StagiaireService;
import tn.iit.gestion_stages.service.UtilisateurService;

// API REST des comptes de connexion
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CompteRestController {

    private final EncadrantService encadrantService;
    private final StagiaireService stagiaireService;
    private final UtilisateurService utilisateurService;

    // GET /api/moi : l'interface CSR choisit l'espace à afficher selon le rôle
    @GetMapping("/moi")
    public CompteDTO moi(@AuthenticationPrincipal CompteConnecte compte) {
        return new CompteDTO(compte.getEmail(), compte.getNom(), compte.getRole(),
                compte.getEncadrantId(), compte.getStagiaireId());
    }

    // Administrateur : crée le compte ou remplace le mot de passe (204)
    @PutMapping("/encadrants/{id}/mot-de-passe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void motDePasseEncadrant(@PathVariable("id") Long id, @Valid @RequestBody MotDePasseDTO dto) {
        utilisateurService.definirMotDePasse(encadrantService.trouverParId(id), dto.motDePasse());
    }

    @PutMapping("/stagiaires/{id}/mot-de-passe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void motDePasseStagiaire(@PathVariable("id") Long id, @Valid @RequestBody MotDePasseDTO dto) {
        utilisateurService.definirMotDePasse(stagiaireService.trouverParId(id), dto.motDePasse());
    }
}
