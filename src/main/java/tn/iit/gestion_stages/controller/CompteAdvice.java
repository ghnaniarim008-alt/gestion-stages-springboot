package tn.iit.gestion_stages.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import tn.iit.gestion_stages.security.CompteConnecte;

// Donne à toutes les pages la personne connectée (le menu dépend de son rôle)
// et l'adresse de l'interface CSR
@ControllerAdvice
public class CompteAdvice {

    @Value("${app.front.url}")
    private String adresseFront;

    @ModelAttribute("compte")
    public CompteConnecte compte(@AuthenticationPrincipal CompteConnecte compte) {
        return compte;
    }

    @ModelAttribute("adresseFront")
    public String adresseFront() {
        return adresseFront;
    }
}
