package tn.iit.gestion_stages.security;

import java.util.function.BiPredicate;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;
import tn.iit.gestion_stages.entity.Role;
import tn.iit.gestion_stages.repository.StageRepository;
import tn.iit.gestion_stages.repository.StagiaireRepository;

// Qui a le droit d'ouvrir l'adresse ? On compare l'{id} de l'adresse avec la personne connectée
@Component
@RequiredArgsConstructor
public class ReglesAcces {

    private final StageRepository stageRepository;
    private final StagiaireRepository stagiaireRepository;

    // L'encadrant, seulement dans son propre espace
    public AuthorizationManager<RequestAuthorizationContext> encadrantLuiMeme() {
        return regle((compte, id) -> id.equals(compte.getEncadrantId()));
    }

    // Le stagiaire, seulement dans son propre espace
    public AuthorizationManager<RequestAuthorizationContext> stagiaireLuiMeme() {
        return regle((compte, id) -> id.equals(compte.getStagiaireId()));
    }

    public AuthorizationManager<RequestAuthorizationContext> adminOuEncadrantLuiMeme() {
        return regle((compte, id) -> estAdmin(compte) || id.equals(compte.getEncadrantId()));
    }

    public AuthorizationManager<RequestAuthorizationContext> adminOuStagiaireLuiMeme() {
        return regle((compte, id) -> estAdmin(compte) || id.equals(compte.getStagiaireId()));
    }

    // Les livrables : le stagiaire qui les dépose et son encadrant
    public AuthorizationManager<RequestAuthorizationContext> stagiaireOuSonEncadrant() {
        return regle((compte, id) -> id.equals(compte.getStagiaireId())
                || compte.getEncadrantId() != null
                && stagiaireRepository.existsByIdAndEncadrantId(id, compte.getEncadrantId()));
    }

    // Un stage et son suivi : l'administrateur, le stagiaire et son encadrant
    public AuthorizationManager<RequestAuthorizationContext> participantAuStage() {
        return regle((compte, id) -> estAdmin(compte)
                || compte.getStagiaireId() != null
                && stageRepository.existsByIdAndStagiaireId(id, compte.getStagiaireId())
                || compte.getEncadrantId() != null
                && stageRepository.existsByIdAndStagiaireEncadrantId(id, compte.getEncadrantId()));
    }

    private boolean estAdmin(CompteConnecte compte) {
        return compte.getRole() == Role.ADMIN;
    }

    private AuthorizationManager<RequestAuthorizationContext> regle(BiPredicate<CompteConnecte, Long> regle) {
        return (authentification, contexte) -> {
            // Une personne non connectée n'a pas de CompteConnecte : refusé
            if (!(authentification.get().getPrincipal() instanceof CompteConnecte compte)) {
                return new AuthorizationDecision(false);
            }
            try {
                Long id = Long.valueOf(contexte.getVariables().get("id"));
                return new AuthorizationDecision(regle.test(compte, id));
            } catch (NumberFormatException e) {
                return new AuthorizationDecision(false);
            }
        };
    }
}
