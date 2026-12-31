package tn.iit.gestion_stages.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.Encadrant;
import tn.iit.gestion_stages.entity.Role;
import tn.iit.gestion_stages.entity.Stagiaire;
import tn.iit.gestion_stages.entity.Utilisateur;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.repository.UtilisateurRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class UtilisateurServiceImpl implements UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    // L'email de connexion ne dépend pas des majuscules
    public static String normaliser(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean encadrantAUnCompte(Long encadrantId) {
        return utilisateurRepository.findByEncadrantId(encadrantId).isPresent();
    }

    @Override
    public boolean stagiaireAUnCompte(Long stagiaireId) {
        return utilisateurRepository.findByStagiaireId(stagiaireId).isPresent();
    }

    @Override
    public void definirMotDePasse(Encadrant encadrant, String motDePasse) {
        Utilisateur utilisateur = utilisateurRepository.findByEncadrantId(encadrant.getId())
                .orElseGet(() -> nouveauCompte(encadrant.getEmail(), Role.ENCADRANT));
        utilisateur.setEncadrant(encadrant);
        enregistrer(utilisateur, motDePasse);
    }

    @Override
    public void definirMotDePasse(Stagiaire stagiaire, String motDePasse) {
        Utilisateur utilisateur = utilisateurRepository.findByStagiaireId(stagiaire.getId())
                .orElseGet(() -> nouveauCompte(stagiaire.getEmail(), Role.STAGIAIRE));
        utilisateur.setStagiaire(stagiaire);
        enregistrer(utilisateur, motDePasse);
    }

    @Override
    public void changerEmail(Encadrant encadrant, String nouvelEmail) {
        changerEmail(utilisateurRepository.findByEncadrantId(encadrant.getId()), nouvelEmail);
    }

    @Override
    public void changerEmail(Stagiaire stagiaire, String nouvelEmail) {
        changerEmail(utilisateurRepository.findByStagiaireId(stagiaire.getId()), nouvelEmail);
    }

    @Override
    public void supprimerCompte(Encadrant encadrant) {
        utilisateurRepository.findByEncadrantId(encadrant.getId()).ifPresent(utilisateurRepository::delete);
    }

    @Override
    public void supprimerCompte(Stagiaire stagiaire) {
        utilisateurRepository.findByStagiaireId(stagiaire.getId()).ifPresent(utilisateurRepository::delete);
    }

    @Override
    public void creerAdministrateurSiAbsent(String email, String motDePasse) {
        if (!utilisateurRepository.existsByRole(Role.ADMIN)) {
            enregistrer(nouveauCompte(email, Role.ADMIN), motDePasse);
        }
    }

    private Utilisateur nouveauCompte(String email, Role role) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(emailLibre(email));
        utilisateur.setRole(role);
        return utilisateur;
    }

    private void changerEmail(Optional<Utilisateur> compte, String nouvelEmail) {
        compte.filter(utilisateur -> !utilisateur.getEmail().equals(normaliser(nouvelEmail)))
                .ifPresent(utilisateur -> utilisateur.setEmail(emailLibre(nouvelEmail)));
    }

    // Règle : un email sert à un seul compte, sinon on ne sait pas quel espace ouvrir
    private String emailLibre(String email) {
        String normalise = normaliser(email);
        if (utilisateurRepository.findByEmail(normalise).isPresent()) {
            throw new RegleMetierException("Un autre compte utilise déjà cet email");
        }
        return normalise;
    }

    private void enregistrer(Utilisateur utilisateur, String motDePasse) {
        // Règle : 8 caractères au moins ; BCrypt accepte 72 octets au plus
        if (motDePasse == null || motDePasse.isBlank() || motDePasse.length() < 8
                || motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegleMetierException("Le mot de passe doit avoir entre 8 et 72 caractères");
        }
        utilisateur.setMotDePasse(passwordEncoder.encode(motDePasse));
        utilisateurRepository.save(utilisateur);
    }
}
