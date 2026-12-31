package tn.iit.gestion_stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Corps de PUT /api/encadrants/{id}/mot-de-passe et /api/stagiaires/{id}/mot-de-passe
public record MotDePasseDTO(
        @NotBlank @Size(min = 8, max = 72) String motDePasse
) {
}
