package tn.iit.gestion_stages.security;

import java.util.Collection;
import java.util.List;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import tn.iit.gestion_stages.entity.Role;
import tn.iit.gestion_stages.entity.Utilisateur;

// La personne connectée, gardée dans la session
@Getter
public class CompteConnecte implements UserDetails {

    private final String email;
    private final String motDePasse;
    private final Role role;
    private final String nom;
    private final Long encadrantId;  // null si ce n'est pas un encadrant
    private final Long stagiaireId;  // null si ce n'est pas un stagiaire

    public CompteConnecte(Utilisateur utilisateur) {
        email = utilisateur.getEmail();
        motDePasse = utilisateur.getMotDePasse();
        role = utilisateur.getRole();
        encadrantId = role == Role.ENCADRANT ? utilisateur.getEncadrant().getId() : null;
        stagiaireId = role == Role.STAGIAIRE ? utilisateur.getStagiaire().getId() : null;
        nom = switch (role) {
            case ADMIN -> "Administrateur";
            case ENCADRANT -> utilisateur.getEncadrant().getPrenom() + " " + utilisateur.getEncadrant().getNom();
            case STAGIAIRE -> utilisateur.getStagiaire().getPrenom() + " " + utilisateur.getStagiaire().getNom();
        };
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return motDePasse;
    }
}
