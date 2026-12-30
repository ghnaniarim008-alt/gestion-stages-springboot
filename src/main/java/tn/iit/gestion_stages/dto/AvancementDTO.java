package tn.iit.gestion_stages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Corps de PUT /api/stagiaires/{id}/avancement
public record AvancementDTO(
        @NotNull @Min(0) @Max(100) Integer avancement
) {
}
