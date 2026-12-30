package tn.iit.gestion_stages.dto;

import java.util.Map;

// Forme unique de toutes les erreurs de l'API
// champs : le message de chaque champ invalide (vide si l'erreur ne vient pas d'un champ)
public record ErreurDTO(
        int status,
        String message,
        Map<String, String> champs
) {
}
