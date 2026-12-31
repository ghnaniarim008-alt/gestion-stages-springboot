package tn.iit.gestion_stages.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.iit.gestion_stages.security.CompteConnecte;

// Spring Security traite lui-même POST /connexion et POST /deconnexion
@Controller
public class ConnexionController {

    @GetMapping("/connexion")
    public String connexion(@AuthenticationPrincipal CompteConnecte compte) {
        return compte == null ? "connexion" : "redirect:/";
    }

    // Affichée quand une personne ouvre un espace qui n'est pas le sien
    @RequestMapping("/acces-refuse")
    public String accesRefuse() {
        return "acces-refuse";
    }
}
