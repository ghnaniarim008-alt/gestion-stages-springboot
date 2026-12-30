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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestion_stages.entity.Stage;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.form.StageForm;
import tn.iit.gestion_stages.service.EntrepriseService;
import tn.iit.gestion_stages.service.StageService;
import tn.iit.gestion_stages.service.StagiaireService;

@Controller
@RequestMapping("/stages")
@RequiredArgsConstructor
public class StageController {

    private final StageService stageService;
    private final StagiaireService stagiaireService;
    private final EntrepriseService entrepriseService;

    // GET /stages : affiche les stages et leurs statistiques
    @GetMapping
    public String lister(Model model) {
        model.addAttribute("stages", stageService.lister());
        model.addAttribute("total", stageService.compterStages());
        model.addAttribute("termines", stageService.compterStagesTermines());
        model.addAttribute("moyenne", stageService.calculerAvancementMoyen());
        return "stages/liste";
    }

    // GET /stages/nouveau : affiche le formulaire vide
    @GetMapping("/nouveau")
    public String afficherFormulaire(Model model) {
        model.addAttribute("stageForm", new StageForm());
        return formulaire(model);
    }

    // POST /stages : enregistre, puis redirige vers la liste
    @PostMapping
    public String enregistrer(@Valid StageForm stageForm, BindingResult erreurs, Model model) {
        if (erreurs.hasErrors()) {
            return formulaire(model);
        }
        try {
            stageService.ajouter(versStage(stageForm), stageForm.getStagiaireId(), stageForm.getEntrepriseId());
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return formulaire(model);
        }
        return "redirect:/stages";
    }

    // GET /stages/3/modifier : affiche le formulaire rempli
    @GetMapping("/{id}/modifier")
    public String afficherModification(@PathVariable("id") Long id, Model model) {
        Stage stage = stageService.trouverParId(id);
        StageForm stageForm = new StageForm();
        stageForm.setSujet(stage.getSujet());
        stageForm.setDateDebut(stage.getDateDebut());
        stageForm.setDateFin(stage.getDateFin());
        stageForm.setStagiaireId(stage.getStagiaire().getId());
        stageForm.setEntrepriseId(stage.getEntreprise().getId());
        model.addAttribute("stageForm", stageForm);
        model.addAttribute("idStage", id);
        return formulaire(model);
    }

    // POST /stages/3 : enregistre le sujet et les dates
    @PostMapping("/{id}")
    public String modifier(@PathVariable("id") Long id, @Valid StageForm stageForm,
                           BindingResult erreurs, Model model) {
        model.addAttribute("idStage", id);
        if (erreurs.hasErrors()) {
            return formulaire(model);
        }
        try {
            stageService.modifier(id, versStage(stageForm));
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return formulaire(model);
        }
        return "redirect:/stages";
    }

    // Le formulaire a besoin des deux listes de choix
    private String formulaire(Model model) {
        model.addAttribute("stagiaires", stagiaireService.lister());
        model.addAttribute("entreprises", entrepriseService.lister());
        return "stages/formulaire";
    }

    // Copie les champs saisis dans l'entité
    private Stage versStage(StageForm stageForm) {
        Stage stage = new Stage();
        stage.setSujet(stageForm.getSujet());
        stage.setDateDebut(stageForm.getDateDebut());
        stage.setDateFin(stageForm.getDateFin());
        return stage;
    }

    // Si un service refuse une action, on affiche son message
    @ExceptionHandler(RegleMetierException.class)
    public String afficherErreur(RegleMetierException e, RedirectAttributes attributs) {
        attributs.addFlashAttribute("erreur", e.getMessage());
        return "redirect:/stages";
    }
}
