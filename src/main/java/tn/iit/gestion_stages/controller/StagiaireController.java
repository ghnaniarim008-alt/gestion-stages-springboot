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
import tn.iit.gestion_stages.entity.Stagiaire;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.service.EncadrantService;
import tn.iit.gestion_stages.service.StagiaireService;

@Controller
@RequestMapping("/stagiaires")
@RequiredArgsConstructor
public class StagiaireController {

    private final StagiaireService stagiaireService;
    private final EncadrantService encadrantService;

    // GET /stagiaires : affiche la liste
    @GetMapping
    public String lister(Model model) {
        model.addAttribute("stagiaires", stagiaireService.lister());
        return "stagiaires/liste";
    }

    // GET /stagiaires/nouveau : affiche le formulaire vide
    @GetMapping("/nouveau")
    public String afficherFormulaire(Model model) {
        model.addAttribute("stagiaire", new Stagiaire());
        return "stagiaires/formulaire";
    }

    // POST /stagiaires : enregistre, puis redirige vers la liste
    @PostMapping
    public String enregistrer(@Valid Stagiaire stagiaire, BindingResult erreurs) {
        if (erreurs.hasErrors()) {
            return "stagiaires/formulaire";
        }
        try {
            stagiaireService.ajouter(stagiaire);
            // On choisit tout de suite son mot de passe
            return "redirect:/stagiaires/" + stagiaire.getId() + "/compte";
        } catch (RegleMetierException e) {
            // Email déjà utilisé : on garde le formulaire rempli
            erreurs.reject("metier", e.getMessage());
            return "stagiaires/formulaire";
        }
    }

    // GET /stagiaires/3/modifier : affiche le formulaire rempli
    @GetMapping("/{id}/modifier")
    public String afficherModification(@PathVariable("id") Long id, Model model) {
        model.addAttribute("stagiaire", stagiaireService.trouverParId(id));
        model.addAttribute("idStagiaire", id);
        return "stagiaires/formulaire";
    }

    // POST /stagiaires/3 : enregistre les modifications
    @PostMapping("/{id}")
    public String modifier(@PathVariable("id") Long id, @Valid Stagiaire stagiaire,
                           BindingResult erreurs, Model model) {
        model.addAttribute("idStagiaire", id);
        if (erreurs.hasErrors()) {
            return "stagiaires/formulaire";
        }
        try {
            stagiaireService.modifier(id, stagiaire);
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return "stagiaires/formulaire";
        }
        return "redirect:/stagiaires";
    }

    // POST /stagiaires/3/supprimer : supprime si la règle métier l'autorise
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable("id") Long id) {
        stagiaireService.supprimer(id);
        return "redirect:/stagiaires";
    }

    // GET /stagiaires/3/encadrant : affiche le choix de l'encadrant
    @GetMapping("/{id}/encadrant")
    public String afficherAffectation(@PathVariable("id") Long id, Model model) {
        model.addAttribute("stagiaire", stagiaireService.trouverParId(id));
        model.addAttribute("encadrants", encadrantService.lister());
        return "stagiaires/affectation";
    }

    // POST /stagiaires/3/encadrant : affecte l'encadrant choisi
    @PostMapping("/{id}/encadrant")
    public String affecter(@PathVariable("id") Long id, @RequestParam("encadrantId") Long encadrantId) {
        stagiaireService.affecterEncadrant(id, encadrantId);
        return "redirect:/stagiaires";
    }

    // Si un service refuse une action, on affiche son message
    @ExceptionHandler(RegleMetierException.class)
    public String afficherErreur(RegleMetierException e, RedirectAttributes attributs) {
        attributs.addFlashAttribute("erreur", e.getMessage());
        return "redirect:/stagiaires";
    }
}
