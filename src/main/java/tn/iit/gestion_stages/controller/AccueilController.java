package tn.iit.gestion_stages.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tn.iit.gestion_stages.security.CompteConnecte;
import tn.iit.gestion_stages.service.StageService;

@Controller
@RequiredArgsConstructor
public class AccueilController {

    private final StageService stageService;

    // GET / : chaque rôle arrive dans son propre espace
    @GetMapping("/")
    public String accueil(@AuthenticationPrincipal CompteConnecte compte, Model model) {
        // Une erreur à montrer : on reste ici, sinon le message serait perdu
        if (!model.containsAttribute("erreur")) {
            switch (compte.getRole()) {
                case ENCADRANT:
                    return "redirect:/espace-encadrant/" + compte.getEncadrantId();
                case STAGIAIRE:
                    return "redirect:/espace-stagiaire/" + compte.getStagiaireId();
                default:
                    break;
            }
        }
        if (compte.getEncadrantId() == null && compte.getStagiaireId() == null) {
            model.addAttribute("total", stageService.compterStages());
            model.addAttribute("termines", stageService.compterStagesTermines());
            model.addAttribute("moyenne", stageService.calculerAvancementMoyen());
        }
        return "accueil";
    }
}
