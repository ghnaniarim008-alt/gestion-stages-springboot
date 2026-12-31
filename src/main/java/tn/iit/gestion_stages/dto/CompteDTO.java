package tn.iit.gestion_stages.dto;

import tn.iit.gestion_stages.entity.Role;

// Réponse de GET /api/moi : la personne connectée (jamais le mot de passe)
public record CompteDTO(
        String email,
        String nom,
        Role role,
        Long encadrantId,
        Long stagiaireId
) {
}
