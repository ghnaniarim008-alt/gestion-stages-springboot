package tn.iit.gestion_stages.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Etape {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String titre;

    @NotNull
    @Column(nullable = false)
    private LocalDate dateLimite;
    

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutEtape statut = StatutEtape.EN_COURS;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;
   
}