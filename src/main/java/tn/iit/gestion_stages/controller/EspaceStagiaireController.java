package tn.iit.gestion_stages.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestion_stages.entity.Livrable;
import tn.iit.gestion_stages.entity.Stage;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.form.LivrableForm;
import tn.iit.gestion_stages.service.EtapeService;
import tn.iit.gestion_stages.service.LivrableService;
import tn.iit.gestion_stages.service.ObservationService;
import tn.iit.gestion_stages.service.ReunionService;
import tn.iit.gestion_stages.service.StageService;
import tn.iit.gestion_stages.service.StagiaireService;

@Controller
@RequestMapping("/espace-stagiaire/{stagiaireId}")
@RequiredArgsConstructor
public class EspaceStagiaireController {

    private final StagiaireService stagiaireService;
    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final LivrableService livrableService;

    // Page principale : le stage, le suivi et les livrables
    @GetMapping
    public String accueil(@PathVariable("stagiaireId") Long stagiaireId, Model model) {
        return pageStagiaire(stagiaireId, model);
    }

    @PostMapping("/avancement")
    public String declarerAvancement(@PathVariable("stagiaireId") Long stagiaireId,
                                     @RequestParam("avancement") int avancement, RedirectAttributes attributs) {
        try {
            stageService.declarerAvancement(stagiaireId, avancement);
        } catch (RegleMetierException e) {
            attributs.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/espace-stagiaire/" + stagiaireId;
    }

    @PostMapping("/livrables")
    public String deposerLivrable(@PathVariable("stagiaireId") Long stagiaireId,
                                  @Valid LivrableForm livrableForm, BindingResult erreurs, Model model) {
        if (erreurs.hasErrors()) {
            return pageStagiaire(stagiaireId, model);
        }
        Livrable livrable = new Livrable();
        livrable.setTitre(livrableForm.getTitre());
        livrable.setLien(livrableForm.getLien());
        livrableService.deposer(livrable, stagiaireId);
        return "redirect:/espace-stagiaire/" + stagiaireId;
    }

    private String pageStagiaire(Long stagiaireId, Model model) {
        model.addAttribute("stagiaire", stagiaireService.trouverParId(stagiaireId));
        model.addAttribute("livrables", livrableService.listerParStagiaire(stagiaireId));
        if (!model.containsAttribute("livrableForm")) {
            model.addAttribute("livrableForm", new LivrableForm());
        }
        try {
            Stage stage = stageService.trouverParStagiaire(stagiaireId);
            model.addAttribute("stage", stage);
            model.addAttribute("etapes", etapeService.listerParStage(stage.getId()));
            model.addAttribute("reunions", reunionService.listerParStage(stage.getId()));
            model.addAttribute("observations", observationService.listerParStage(stage.getId()));
        } catch (RegleMetierException e) {
            // Un étudiant peut être enregistré avant d'avoir un stage
            model.addAttribute("sansStage", e.getMessage());
        }
        return "espace-stagiaire/accueil";
    }

    // Si un service refuse une action, on affiche son message
    @ExceptionHandler(RegleMetierException.class)
    public String afficherErreur(RegleMetierException e, RedirectAttributes attributs) {
        attributs.addFlashAttribute("erreur", e.getMessage());
        return "redirect:/";
    }
}
