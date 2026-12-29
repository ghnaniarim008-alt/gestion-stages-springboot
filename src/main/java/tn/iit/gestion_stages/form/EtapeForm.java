package tn.iit.gestion_stages.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

// Champs saisis pour ajouter une étape
@Getter
@Setter
public class EtapeForm {

    @NotBlank
    @Size(max = 255)
    private String titre;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateLimite;
}
