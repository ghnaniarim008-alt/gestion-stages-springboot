package tn.iit.gestion_stages.dto;

import jakarta.validation.constraints.NotNull;

// Corps de PUT /api/stagiaires/{id}/encadrant
public record AffectationDTO(
        @NotNull Long encadrantId
) {
}
