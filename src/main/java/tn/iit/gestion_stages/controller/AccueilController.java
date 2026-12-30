package tn.iit.gestion_stages.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tn.iit.gestion_stages.service.EncadrantService;
import tn.iit.gestion_stages.service.StagiaireService;

@Controller
@RequiredArgsConstructor
public class AccueilController {

    private final EncadrantService encadrantService;
    private final StagiaireService stagiaireService;

    // GET / : choix de l'espace (administrateur, encadrant ou étudiant)
    @GetMapping("/")
    public String accueil(Model model) {
        model.addAttribute("encadrants", encadrantService.lister());
        model.addAttribute("stagiaires", stagiaireService.lister());
        return "accueil";
    }
}
