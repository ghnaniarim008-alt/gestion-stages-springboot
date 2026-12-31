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
import tn.iit.gestion_stages.entity.Etape;
import tn.iit.gestion_stages.entity.Observation;
import tn.iit.gestion_stages.entity.Reunion;
import tn.iit.gestion_stages.entity.Stage;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.form.EtapeForm;
import tn.iit.gestion_stages.form.ObservationForm;
import tn.iit.gestion_stages.form.ReunionForm;
import tn.iit.gestion_stages.service.EncadrantService;
import tn.iit.gestion_stages.service.EtapeService;
import tn.iit.gestion_stages.service.LivrableService;
import tn.iit.gestion_stages.service.ObservationService;
import tn.iit.gestion_stages.service.ReunionService;
import tn.iit.gestion_stages.service.StageService;
import tn.iit.gestion_stages.service.StagiaireService;

@Controller
@RequestMapping("/espace-encadrant/{encadrantId}")
@RequiredArgsConstructor
public class EspaceEncadrantController {

    private final EncadrantService encadrantService;
    private final StagiaireService stagiaireService;
    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final LivrableService livrableService;

    // Page principale : les stagiaires affectés et leurs stages
    @GetMapping
    public String accueil(@PathVariable("encadrantId") Long encadrantId, Model model) {
        model.addAttribute("encadrant", encadrantService.trouverParId(encadrantId));
        model.addAttribute("stagiaires", stagiaireService.listerParEncadrant(encadrantId));
        model.addAttribute("stages", stageService.listerParEncadrant(encadrantId));
        return "espace-encadrant/accueil";
    }

    // Page de suivi d'un stage
    @GetMapping("/stages/{stageId}")
    public String suivre(@PathVariable("encadrantId") Long encadrantId, @PathVariable("stageId") Long stageId, Model model) {
        return pageSuivi(encadrantId, stageId, model);
    }

    @PostMapping("/stages/{stageId}/etapes")
    public String ajouterEtape(@PathVariable("encadrantId") Long encadrantId, @PathVariable("stageId") Long stageId,
                               @Valid EtapeForm etapeForm, BindingResult erreurs, Model model) {
        if (erreurs.hasErrors()) {
            return pageSuivi(encadrantId, stageId, model);
        }
        Etape etape = new Etape();
        etape.setTitre(etapeForm.getTitre());
        etape.setDateLimite(etapeForm.getDateLimite());
        etapeService.ajouter(etape, stageId, encadrantId);
        return versSuivi(encadrantId, stageId);
    }

    @PostMapping("/stages/{stageId}/etapes/{etapeId}/valider")
    public String validerEtape(@PathVariable("encadrantId") Long encadrantId, @PathVariable("stageId") Long stageId,
                               @PathVariable("etapeId") Long etapeId) {
        etapeService.valider(etapeId, encadrantId);
        return versSuivi(encadrantId, stageId);
    }

    // L'encadrant fixe l'avancement du stage
    @PostMapping("/stages/{stageId}/avancement")
    public String modifierAvancement(@PathVariable("encadrantId") Long encadrantId, @PathVariable("stageId") Long stageId,
                                     @RequestParam("avancement") int avancement, RedirectAttributes attributs) {
        // trouverPourEncadrant : si ce n'est pas son stage, afficherErreur prend le relais
        stageService.trouverPourEncadrant(stageId, encadrantId);
        try {
            stageService.modifierAvancement(stageId, encadrantId, avancement);
        } catch (RegleMetierException e) {
            attributs.addFlashAttribute("erreur", e.getMessage());
        }
        return versSuivi(encadrantId, stageId);
    }

    @PostMapping("/stages/{stageId}/observations")
    public String ajouterObservation(@PathVariable("encadrantId") Long encadrantId, @PathVariable("stageId") Long stageId,
                                     @Valid ObservationForm observationForm, BindingResult erreurs, Model model) {
        if (erreurs.hasErrors()) {
            return pageSuivi(encadrantId, stageId, model);
        }
        Observation observation = new Observation();
        observation.setTexte(observationForm.getTexte());
        observation.setRecommandation(observationForm.getRecommandation());
        observationService.ajouter(observation, stageId, encadrantId);
        return versSuivi(encadrantId, stageId);
    }

    @PostMapping("/stages/{stageId}/reunions")
    public String planifierReunion(@PathVariable("encadrantId") Long encadrantId, @PathVariable("stageId") Long stageId,
                                   @Valid ReunionForm reunionForm, BindingResult erreurs, Model model) {
        if (erreurs.hasErrors()) {
            return pageSuivi(encadrantId, stageId, model);
        }
        reunionService.planifier(versReunion(reunionForm), stageId, encadrantId);
        return versSuivi(encadrantId, stageId);
    }

    @GetMapping("/stages/{stageId}/reunions/{reunionId}/modifier")
    public String afficherReunion(@PathVariable("encadrantId") Long encadrantId, @PathVariable("stageId") Long stageId,
                                  @PathVariable("reunionId") Long reunionId, Model model) {
        Stage stage = stageService.trouverPourEncadrant(stageId, encadrantId);
        // Le service n'a pas de recherche par id : on cherche dans les réunions du stage
        Reunion reunion = reunionService.listerParStage(stage.getId()).stream()
                .filter(r -> r.getId().equals(reunionId))
                .findFirst()
                .orElseThrow(() -> new RegleMetierException("Réunion introuvable"));
        ReunionForm reunionForm = new ReunionForm();
        reunionForm.setDateHeure(reunion.getDateHeure());
        reunionForm.setLieu(reunion.getLieu());
        reunionForm.setCompteRendu(reunion.getCompteRendu());
        model.addAttribute("reunionForm", reunionForm);
        return "espace-encadrant/reunion";
    }

    @PostMapping("/stages/{stageId}/reunions/{reunionId}")
    public String modifierReunion(@PathVariable("encadrantId") Long encadrantId, @PathVariable("stageId") Long stageId,
                                  @PathVariable("reunionId") Long reunionId,
                                  @Valid ReunionForm reunionForm, BindingResult erreurs) {
        if (erreurs.hasErrors()) {
            return "espace-encadrant/reunion";
        }
        reunionService.modifier(reunionId, versReunion(reunionForm), encadrantId);
        return versSuivi(encadrantId, stageId);
    }

    @PostMapping("/stages/{stageId}/reunions/{reunionId}/supprimer")
    public String supprimerReunion(@PathVariable("encadrantId") Long encadrantId, @PathVariable("stageId") Long stageId,
                                   @PathVariable("reunionId") Long reunionId) {
        reunionService.supprimer(reunionId, encadrantId);
        return versSuivi(encadrantId, stageId);
    }

    // Prépare la page de suivi : le stage, ses listes et les formulaires
    private String pageSuivi(Long encadrantId, Long stageId, Model model) {
        Stage stage = stageService.trouverPourEncadrant(stageId, encadrantId);
        model.addAttribute("stage", stage);
        model.addAttribute("etapes", etapeService.listerParStage(stageId));
        model.addAttribute("reunions", reunionService.listerParStage(stageId));
        model.addAttribute("observations", observationService.listerParStage(stageId));
        model.addAttribute("livrables", livrableService.listerParStagiaire(stage.getStagiaire().getId()));
        // Un formulaire refusé est déjà dans le modèle : on ne l'écrase pas
        if (!model.containsAttribute("etapeForm")) {
            model.addAttribute("etapeForm", new EtapeForm());
        }
        if (!model.containsAttribute("reunionForm")) {
            model.addAttribute("reunionForm", new ReunionForm());
        }
        if (!model.containsAttribute("observationForm")) {
            model.addAttribute("observationForm", new ObservationForm());
        }
        return "espace-encadrant/suivi";
    }

    private String versSuivi(Long encadrantId, Long stageId) {
        return "redirect:/espace-encadrant/" + encadrantId + "/stages/" + stageId;
    }

    private Reunion versReunion(ReunionForm reunionForm) {
        Reunion reunion = new Reunion();
        reunion.setDateHeure(reunionForm.getDateHeure());
        reunion.setLieu(reunionForm.getLieu());
        reunion.setCompteRendu(reunionForm.getCompteRendu());
        return reunion;
    }

    // Si un service refuse une action, on affiche son message
    @ExceptionHandler(RegleMetierException.class)
    public String afficherErreur(RegleMetierException e, RedirectAttributes attributs) {
        attributs.addFlashAttribute("erreur", e.getMessage());
        return "redirect:/";
    }
}
