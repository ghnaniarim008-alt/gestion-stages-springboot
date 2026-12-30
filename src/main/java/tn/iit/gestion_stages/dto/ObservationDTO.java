package tn.iit.gestion_stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

// Observation de l'encadrant ; date est en lecture seule (date du jour)
public record ObservationDTO(
        Long id,
        @NotBlank @Size(max = 2000) String texte,
        @Size(max = 2000) String recommandation,
        LocalDate date
) {
}
