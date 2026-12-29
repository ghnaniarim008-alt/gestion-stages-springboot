package tn.iit.gestion_stages.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// Champs saisis pour déposer un livrable
@Getter
@Setter
public class LivrableForm {

    @NotBlank
    @Size(max = 255)
    private String titre;

    // Seules les adresses web sont acceptées (refuse par exemple "javascript:...")
    @NotBlank
    @Size(max = 255)
    @Pattern(regexp = "https?://.+", message = "doit commencer par http:// ou https://")
    private String lien;
}
