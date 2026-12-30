package tn.iit.gestion_stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

// Données d'un stage échangées en JSON
// L'entité contient des objets (stagiaire, entreprise) : le DTO ne garde que l'id et le nom
// avancement et les noms sont en lecture seule
public record StageDTO(
        Long id,
        @NotBlank @Size(max = 255) String sujet,
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        Integer avancement,
        @NotNull Long stagiaireId,
        String stagiaireNom,
        @NotNull Long entrepriseId,
        String entrepriseNom,
        String encadrantNom
) {
}
