package tn.iit.gestion_stages.dto;

// Réponse de GET /api/stages/statistiques
public record StatistiquesDTO(
        long total,
        long termines,
        double avancementMoyen
) {
}
