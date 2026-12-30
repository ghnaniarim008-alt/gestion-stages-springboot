package tn.iit.gestion_stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import tn.iit.gestion_stages.entity.StatutEtape;

// Étape de progression ; statut est en lecture seule (il change par la validation)
public record EtapeDTO(
        Long id,
        @NotBlank @Size(max = 255) String titre,
        @NotNull LocalDate dateLimite,
        StatutEtape statut
) {
}
