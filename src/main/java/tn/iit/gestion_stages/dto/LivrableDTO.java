package tn.iit.gestion_stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

// Livrable déposé par l'étudiant ; dateDepot est en lecture seule
// Seules les adresses web sont acceptées (refuse par exemple "javascript:...")
public record LivrableDTO(
        Long id,
        @NotBlank @Size(max = 255) String titre,
        @NotBlank @Size(max = 255) @Pattern(regexp = "https?://.+", message = "doit commencer par http:// ou https://") String lien,
        LocalDate dateDepot
) {
}
