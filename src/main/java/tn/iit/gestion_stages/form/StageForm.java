package tn.iit.gestion_stages.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

// Champs saisis dans le formulaire d'un stage
@Getter
@Setter
public class StageForm {

    @NotBlank
    @Size(max = 255)
    private String sujet;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebut;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFin;

    @NotNull
    private Long stagiaireId;

    @NotNull
    private Long entrepriseId;
}
