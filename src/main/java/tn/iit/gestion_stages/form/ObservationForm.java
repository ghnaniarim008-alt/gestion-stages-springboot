package tn.iit.gestion_stages.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// Champs saisis pour une observation
@Getter
@Setter
public class ObservationForm {

    @NotBlank
    @Size(max = 2000)
    private String texte;

    @Size(max = 2000)
    private String recommandation;
}
