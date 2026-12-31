package tn.iit.gestion_stages.entity;

import jakarta.persistence.*;
import lombok.*;

// Un compte de connexion. Un compte ENCADRANT est lié à un encadrant,
// un compte STAGIAIRE est lié à un stagiaire, un compte ADMIN n'est lié à personne
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    // Mot de passe haché avec BCrypt, jamais en clair
    @Column(nullable = false)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id", unique = true)
    private Encadrant encadrant;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stagiaire_id", unique = true)
    private Stagiaire stagiaire;
}
