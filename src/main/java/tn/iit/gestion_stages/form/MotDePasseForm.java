package tn.iit.gestion_stages.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// Mot de passe choisi par l'administrateur pour un compte
@Getter
@Setter
public class MotDePasseForm {
    @NotBlank
    @Size(min = 8, max = 72)
    private String motDePasse;
}
