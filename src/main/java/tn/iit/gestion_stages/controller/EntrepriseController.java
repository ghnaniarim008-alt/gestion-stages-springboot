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
import tn.iit.gestion_stages.entity.Entreprise;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.service.EntrepriseService;

@Controller
@RequestMapping("/entreprises")
@RequiredArgsConstructor
public class EntrepriseController {

    private final EntrepriseService entrepriseService;

    // GET /entreprises : affiche la liste
    @GetMapping
    public String lister(Model model) {
        model.addAttribute("entreprises", entrepriseService.lister());
        return "entreprises/liste";
    }

    // GET /entreprises/nouveau : affiche le formulaire vide
    @GetMapping("/nouveau")
    public String afficherFormulaire(Model model) {
        model.addAttribute("entreprise", new Entreprise());
        return "entreprises/formulaire";
    }

    // POST /entreprises : enregistre, puis redirige vers la liste
    @PostMapping
    public String enregistrer(@Valid Entreprise entreprise, BindingResult erreurs) {
        if (erreurs.hasErrors()) {
            return "entreprises/formulaire";
        }
        entrepriseService.ajouter(entreprise);
        return "redirect:/entreprises";
    }

    // GET /entreprises/3/modifier : affiche le formulaire rempli
    @GetMapping("/{id}/modifier")
    public String afficherModification(@PathVariable("id") Long id, Model model) {
        model.addAttribute("entreprise", entrepriseService.trouverParId(id));
        model.addAttribute("idEntreprise", id);
        return "entreprises/formulaire";
    }

    // POST /entreprises/3 : enregistre les modifications
    @PostMapping("/{id}")
    public String modifier(@PathVariable("id") Long id, @Valid Entreprise entreprise,
                           BindingResult erreurs, Model model) {
        if (erreurs.hasErrors()) {
            model.addAttribute("idEntreprise", id);
            return "entreprises/formulaire";
        }
        entrepriseService.modifier(id, entreprise);
        return "redirect:/entreprises";
    }

    // POST /entreprises/3/supprimer : supprime si la règle métier l'autorise
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable("id") Long id) {
        entrepriseService.supprimer(id);
        return "redirect:/entreprises";
    }

    // Si un service refuse une action, on affiche son message dans la liste
    @ExceptionHandler(RegleMetierException.class)
    public String afficherErreur(RegleMetierException e, RedirectAttributes attributs) {
        attributs.addFlashAttribute("erreur", e.getMessage());
        return "redirect:/entreprises";
    }
}
