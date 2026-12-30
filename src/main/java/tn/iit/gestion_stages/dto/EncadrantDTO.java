package tn.iit.gestion_stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Données d'un encadrant échangées en JSON
public record EncadrantDTO(
        Long id,
        @NotBlank @Size(max = 255) String nom,
        @NotBlank @Size(max = 255) String prenom,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 255) String specialite
) {
}
