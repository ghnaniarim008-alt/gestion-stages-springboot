package tn.iit.gestion_stages.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

// Réunion de suivi
public record ReunionDTO(
        Long id,
        @NotNull LocalDateTime dateHeure,
        @Size(max = 255) String lieu,
        @Size(max = 2000) String compteRendu
) {
}
