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
import tn.iit.gestion_stages.entity.Encadrant;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.service.EncadrantService;

@Controller
@RequestMapping("/encadrants")
@RequiredArgsConstructor
public class EncadrantController {

    private final EncadrantService encadrantService;

    // GET /encadrants : affiche la liste
    @GetMapping
    public String lister(Model model) {
        model.addAttribute("encadrants", encadrantService.lister());
        return "encadrants/liste";
    }

    // GET /encadrants/nouveau : affiche le formulaire vide
    @GetMapping("/nouveau")
    public String afficherFormulaire(Model model) {
        model.addAttribute("encadrant", new Encadrant());
        return "encadrants/formulaire";
    }

    // POST /encadrants : enregistre, puis redirige vers la liste
    @PostMapping
    public String enregistrer(@Valid Encadrant encadrant, BindingResult erreurs) {
        if (erreurs.hasErrors()) {
            return "encadrants/formulaire";
        }
        try {
            encadrantService.ajouter(encadrant);
            // On choisit tout de suite son mot de passe
            return "redirect:/encadrants/" + encadrant.getId() + "/compte";
        } catch (RegleMetierException e) {
            // Email déjà utilisé : on garde le formulaire rempli
            erreurs.reject("metier", e.getMessage());
            return "encadrants/formulaire";
        }
    }

    // GET /encadrants/3/modifier : affiche le formulaire rempli
    @GetMapping("/{id}/modifier")
    public String afficherModification(@PathVariable("id") Long id, Model model) {
        model.addAttribute("encadrant", encadrantService.trouverParId(id));
        model.addAttribute("idEncadrant", id);
        return "encadrants/formulaire";
    }

    // POST /encadrants/3 : enregistre les modifications
    @PostMapping("/{id}")
    public String modifier(@PathVariable("id") Long id, @Valid Encadrant encadrant,
                           BindingResult erreurs, Model model) {
        model.addAttribute("idEncadrant", id);
        if (erreurs.hasErrors()) {
            return "encadrants/formulaire";
        }
        try {
            encadrantService.modifier(id, encadrant);
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return "encadrants/formulaire";
        }
        return "redirect:/encadrants";
    }

    // POST /encadrants/3/supprimer : supprime si la règle métier l'autorise
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable("id") Long id) {
        encadrantService.supprimer(id);
        return "redirect:/encadrants";
    }

    // Si un service refuse une action, on affiche son message
    @ExceptionHandler(RegleMetierException.class)
    public String afficherErreur(RegleMetierException e, RedirectAttributes attributs) {
        attributs.addFlashAttribute("erreur", e.getMessage());
        return "redirect:/encadrants";
    }
}
