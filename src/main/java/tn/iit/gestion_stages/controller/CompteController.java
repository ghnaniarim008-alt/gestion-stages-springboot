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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestion_stages.entity.Encadrant;
import tn.iit.gestion_stages.entity.Stagiaire;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.form.MotDePasseForm;
import tn.iit.gestion_stages.service.EncadrantService;
import tn.iit.gestion_stages.service.StagiaireService;
import tn.iit.gestion_stages.service.UtilisateurService;

// L'administrateur donne un mot de passe aux encadrants et aux stagiaires
@Controller
@RequiredArgsConstructor
public class CompteController {

    private final EncadrantService encadrantService;
    private final StagiaireService stagiaireService;
    private final UtilisateurService utilisateurService;

    @GetMapping("/encadrants/{id}/compte")
    public String compteEncadrant(@PathVariable("id") Long id, Model model) {
        model.addAttribute("motDePasseForm", new MotDePasseForm());
        return page(encadrantService.trouverParId(id), model);
    }

    @PostMapping("/encadrants/{id}/compte")
    public String enregistrerEncadrant(@PathVariable("id") Long id, @Valid MotDePasseForm motDePasseForm,
                                       BindingResult erreurs, Model model, RedirectAttributes attributs) {
        Encadrant encadrant = encadrantService.trouverParId(id);
        if (!erreurs.hasErrors()) {
            try {
                utilisateurService.definirMotDePasse(encadrant, motDePasseForm.getMotDePasse());
                attributs.addFlashAttribute("succes", "Compte prêt : connexion avec " + encadrant.getEmail());
                return "redirect:/encadrants";
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return page(encadrant, model);
    }

    @GetMapping("/stagiaires/{id}/compte")
    public String compteStagiaire(@PathVariable("id") Long id, Model model) {
        model.addAttribute("motDePasseForm", new MotDePasseForm());
        return page(stagiaireService.trouverParId(id), model);
    }

    @PostMapping("/stagiaires/{id}/compte")
    public String enregistrerStagiaire(@PathVariable("id") Long id, @Valid MotDePasseForm motDePasseForm,
                                       BindingResult erreurs, Model model, RedirectAttributes attributs) {
        Stagiaire stagiaire = stagiaireService.trouverParId(id);
        if (!erreurs.hasErrors()) {
            try {
                utilisateurService.definirMotDePasse(stagiaire, motDePasseForm.getMotDePasse());
                attributs.addFlashAttribute("succes", "Compte prêt : connexion avec " + stagiaire.getEmail());
                return "redirect:/stagiaires";
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return page(stagiaire, model);
    }

    private String page(Encadrant encadrant, Model model) {
        return page(encadrant.getId(), encadrant.getPrenom() + " " + encadrant.getNom(), encadrant.getEmail(),
                utilisateurService.encadrantAUnCompte(encadrant.getId()), "/encadrants", model);
    }

    private String page(Stagiaire stagiaire, Model model) {
        return page(stagiaire.getId(), stagiaire.getPrenom() + " " + stagiaire.getNom(), stagiaire.getEmail(),
                utilisateurService.stagiaireAUnCompte(stagiaire.getId()), "/stagiaires", model);
    }

    private String page(Long id, String nom, String email, boolean existe, String retour, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("nom", nom);
        model.addAttribute("email", email);
        model.addAttribute("existe", existe);
        model.addAttribute("retour", retour);
        return "compte";
    }

    // La personne n'existe pas
    @ExceptionHandler(RegleMetierException.class)
    public String afficherErreur(RegleMetierException e, RedirectAttributes attributs) {
        attributs.addFlashAttribute("erreur", e.getMessage());
        return "redirect:/";
    }
}
