package tn.iit.gestion_stages.service;

import tn.iit.gestion_stages.entity.Encadrant;
import tn.iit.gestion_stages.entity.Stagiaire;

// Gestion des comptes de connexion
public interface UtilisateurService {
    boolean encadrantAUnCompte(Long encadrantId);
    boolean stagiaireAUnCompte(Long stagiaireId);

    // Créent le compte, ou remplacent le mot de passe si le compte existe
    void definirMotDePasse(Encadrant encadrant, String motDePasse);
    void definirMotDePasse(Stagiaire stagiaire, String motDePasse);

    // Le compte suit l'email et la suppression de la personne
    void changerEmail(Encadrant encadrant, String nouvelEmail);
    void changerEmail(Stagiaire stagiaire, String nouvelEmail);
    void supprimerCompte(Encadrant encadrant);
    void supprimerCompte(Stagiaire stagiaire);

    // Crée le premier administrateur, seulement s'il n'y en a pas
    void creerAdministrateurSiAbsent(String email, String motDePasse);
}
