package tn.iit.gestion_stages.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import tn.iit.gestion_stages.security.CompteConnecte;

// Donne la personne connectée à toutes les pages : le menu dépend de son rôle
@ControllerAdvice
public class CompteAdvice {

    @ModelAttribute("compte")
    public CompteConnecte compte(@AuthenticationPrincipal CompteConnecte compte) {
        return compte;
    }
}
