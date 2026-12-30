package tn.iit.gestion_stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Données d'une entreprise échangées en JSON
public record EntrepriseDTO(
        Long id,
        @NotBlank @Size(max = 255) String nom,
        @Size(max = 255) String adresse,
        @Email @Size(max = 255) String email,
        @Size(max = 255) String telephone
) {
}
