package tn.iit.gestion_stages.controller.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.iit.gestion_stages.entity.Stagiaire;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.service.StagiaireService;

// Teste le contrôleur seul : le service est simulé, pas besoin de base de données
class StagiaireRestControllerTest {

    private StagiaireService stagiaireService;
    private MockMvc mvc;

    @BeforeEach
    void preparer() {
        stagiaireService = mock(StagiaireService.class);
        mvc = MockMvcBuilders.standaloneSetup(new StagiaireRestController(stagiaireService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void ajoutValideRenvoie201() throws Exception {
        when(stagiaireService.ajouter(any(Stagiaire.class))).thenAnswer(appel -> appel.getArgument(0));

        mvc.perform(post("/api/stagiaires").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Trabelsi","prenom":"Amine","email":"amine@iit.tn","classe":"GL3"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Trabelsi"))
                .andExpect(jsonPath("$.encadrantId").isEmpty());
    }

    @Test
    void ajoutInvalideRenvoie400EtLesChamps() throws Exception {
        mvc.perform(post("/api/stagiaires").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"","prenom":"Amine","email":"pas-un-email"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.nom").exists())
                .andExpect(jsonPath("$.champs.email").exists());
        verify(stagiaireService, never()).ajouter(any());
    }

    @Test
    void stagiaireAbsentRenvoie404() throws Exception {
        when(stagiaireService.trouverParId(99L)).thenThrow(new RegleMetierException("Stagiaire introuvable"));

        mvc.perform(get("/api/stagiaires/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Stagiaire introuvable"));
    }

    @Test
    void suppressionInterditeRenvoie409() throws Exception {
        doThrow(new RegleMetierException("Ce stagiaire a un stage")).when(stagiaireService).supprimer(1L);

        mvc.perform(delete("/api/stagiaires/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ce stagiaire a un stage"));
    }
}
