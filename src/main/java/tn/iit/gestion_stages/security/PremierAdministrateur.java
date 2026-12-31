package tn.iit.gestion_stages.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import tn.iit.gestion_stages.service.UtilisateurService;

// Au démarrage : sans administrateur, personne ne pourrait créer les autres comptes
@Component
@RequiredArgsConstructor
public class PremierAdministrateur implements ApplicationRunner {

    private final UtilisateurService utilisateurService;

    @Value("${app.admin.email}")
    private String email;

    @Value("${app.admin.mot-de-passe}")
    private String motDePasse;

    @Override
    public void run(ApplicationArguments arguments) {
        utilisateurService.creerAdministrateurSiAbsent(email, motDePasse);
    }
}
