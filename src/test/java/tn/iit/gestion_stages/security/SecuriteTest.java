package tn.iit.gestion_stages.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.*;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.repository.UtilisateurRepository;
import tn.iit.gestion_stages.service.*;

// Chaque acteur se connecte vraiment, puis essaie d'ouvrir son espace et celui des autres
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecuriteTest {

    private static final String MOT_DE_PASSE = "motdepasse1";
    private static final String FRONT = "http://localhost:3000";

    @Autowired private MockMvc mvc;
    @Autowired private EncadrantService encadrantService;
    @Autowired private StagiaireService stagiaireService;
    @Autowired private EntrepriseService entrepriseService;
    @Autowired private StageService stageService;
    @Autowired private UtilisateurService utilisateurService;
    @Autowired private UtilisateurRepository utilisateurRepository;

    private Encadrant ali;
    private Encadrant sana;
    private Stagiaire sarra;
    private Stagiaire ines;
    private Stage stage;

    @BeforeEach
    void preparer() {
        ali = encadrant("Ali", "ali.securite@iit.tn");
        sana = encadrant("Sana", "sana.securite@iit.tn");
        sarra = stagiaire("Sarra", "sarra.securite@iit.tn");
        ines = stagiaire("Ines", "ines.securite@iit.tn");
        stagiaireService.affecterEncadrant(sarra.getId(), ali.getId());

        Entreprise entreprise = new Entreprise();
        entreprise.setNom("Vermeg");
        entrepriseService.ajouter(entreprise);
        stage = new Stage();
        stage.setSujet("Application web");
        stage.setDateDebut(LocalDate.of(2027, 2, 1));
        stage.setDateFin(LocalDate.of(2027, 6, 30));
        stageService.ajouter(stage, sarra.getId(), entreprise.getId());
    }

    @Test
    void sansConnexionToutEstFerme() throws Exception {
        mvc.perform(get("/stages")).andExpect(redirectedUrl("/connexion"));
        mvc.perform(get("/api/stages")).andExpect(status().isUnauthorized());
    }

    @Test
    void mauvaisMotDePasseRefuse() throws Exception {
        mvc.perform(avecJeton(post("/connexion")).param("email", ali.getEmail()).param("motDePasse", "faux"))
                .andExpect(redirectedUrl("/connexion?erreur"));
    }

    // L'interface CSR est servie par Node : elle se connecte par l'API, sans redirection
    @Test
    void connexionDepuisLInterfaceCsr() throws Exception {
        mvc.perform(avecJeton(post("/api/connexion")).header("Origin", FRONT)
                        .param("email", ali.getEmail()).param("motDePasse", "faux"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect"));

        MockHttpSession session = (MockHttpSession) mvc.perform(avecJeton(post("/api/connexion")).header("Origin", FRONT)
                        .param("email", ali.getEmail()).param("motDePasse", MOT_DE_PASSE))
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
        mvc.perform(get("/api/moi").session(session)).andExpect(jsonPath("$.role").value("ENCADRANT"));
    }

    @Test
    void corsAccepteSeulementNotreInterface() throws Exception {
        mvc.perform(options("/api/stages").header("Origin", FRONT).header("Access-Control-Request-Method", "PUT"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONT));
        mvc.perform(options("/api/stages").header("Origin", "http://autre-site.example")
                        .header("Access-Control-Request-Method", "PUT"))
                .andExpect(status().isForbidden());
    }

    @Test
    void lEncadrantResteDansSonEspace() throws Exception {
        MockHttpSession session = connecter(ali.getEmail());
        mvc.perform(get("/espace-encadrant/" + ali.getId()).session(session)).andExpect(status().isOk());
        mvc.perform(get("/espace-encadrant/" + sana.getId()).session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/espace-stagiaire/" + sarra.getId()).session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/stagiaires").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/stages").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/encadrants/" + sana.getId() + "/stages").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/stagiaires/" + sarra.getId() + "/livrables").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/stagiaires/" + ines.getId() + "/livrables").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void leStagiaireResteDansSonEspace() throws Exception {
        MockHttpSession session = connecter(ines.getEmail());
        mvc.perform(get("/espace-stagiaire/" + ines.getId()).session(session)).andExpect(status().isOk());
        mvc.perform(get("/espace-stagiaire/" + sarra.getId()).session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/encadrants").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/stages/" + stage.getId() + "/observations").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/stagiaires/" + ines.getId() + "/stage").session(session)).andExpect(status().isNotFound());
    }

    @Test
    void lEncadrantFixeLAvancementDeSonStage() throws Exception {
        String adresse = "/stages/" + stage.getId() + "/avancement";
        mvc.perform(avecJeton(put("/api/encadrants/" + ali.getId() + adresse)).session(connecter(ali.getEmail()))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"avancement\":45}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avancement").value(45));
        mvc.perform(avecJeton(put("/api/encadrants/" + sana.getId() + adresse)).session(connecter(sana.getEmail()))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"avancement\":90}"))
                .andExpect(status().isConflict());
        assertThat(stageService.trouverParId(stage.getId()).getAvancement()).isEqualTo(45);
    }

    @Test
    void uneActionSansJetonCsrfEstRefusee() throws Exception {
        mvc.perform(post("/espace-stagiaire/" + sarra.getId() + "/avancement").param("avancement", "50")
                        .session(connecter(sarra.getEmail())))
                .andExpect(status().isForbidden());
    }

    @Test
    void leMotDePasseEstHacheEtAssezLong() {
        String enregistre = utilisateurRepository.findByEmail(ali.getEmail()).orElseThrow().getMotDePasse();
        assertThat(enregistre).startsWith("$2").doesNotContain(MOT_DE_PASSE);
        assertThatThrownBy(() -> utilisateurService.definirMotDePasse(ali, "court"))
                .isInstanceOf(RegleMetierException.class);
    }

    // ---------------------------------------------------------------- Outils

    private MockHttpSession connecter(String email) throws Exception {
        return (MockHttpSession) mvc.perform(avecJeton(post("/connexion"))
                        .param("email", email).param("motDePasse", MOT_DE_PASSE))
                .andExpect(redirectedUrl("/"))
                .andReturn().getRequest().getSession(false);
    }

    // Comme le navigateur : on lit le jeton dans le cookie et on le renvoie dans l'en-tête
    private MockHttpServletRequestBuilder avecJeton(MockHttpServletRequestBuilder requete) throws Exception {
        Cookie jeton = mvc.perform(get("/connexion")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        return requete.cookie(jeton).header("X-XSRF-TOKEN", jeton.getValue());
    }

    private Encadrant encadrant(String nom, String email) {
        Encadrant encadrant = new Encadrant();
        encadrant.setNom(nom);
        encadrant.setPrenom("Test");
        encadrant.setEmail(email);
        encadrantService.ajouter(encadrant);
        utilisateurService.definirMotDePasse(encadrant, MOT_DE_PASSE);
        return encadrant;
    }

    private Stagiaire stagiaire(String nom, String email) {
        Stagiaire stagiaire = new Stagiaire();
        stagiaire.setNom(nom);
        stagiaire.setPrenom("Test");
        stagiaire.setEmail(email);
        stagiaireService.ajouter(stagiaire);
        utilisateurService.definirMotDePasse(stagiaire, MOT_DE_PASSE);
        return stagiaire;
    }
}
