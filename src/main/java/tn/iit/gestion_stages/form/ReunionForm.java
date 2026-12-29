package tn.iit.gestion_stages.form;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

// Champs saisis pour une réunion de suivi
@Getter
@Setter
public class ReunionForm {

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dateHeure;

    @Size(max = 255)
    private String lieu;

    @Size(max = 2000)
    private String compteRendu;
}
