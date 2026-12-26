package tn.iit.gestion_stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.*;
import tn.iit.gestion_stages.exception.RegleMetierException;

@SpringBootTest
@Transactional
class EtapeServiceTest {

    @Autowired private EncadrantService encadrantService;
    @Autowired private StagiaireService stagiaireService;
    @Autowired private EntrepriseService entrepriseService;
    @Autowired private StageService stageService;
    @Autowired private EtapeService etapeService;

    @Test
    void seulLeBonEncadrantValideUneEtape() {
        // PRÉPARER : deux encadrants
        Encadrant ali = creerEncadrant("Ali", "ali.etape@iit.tn");
        Encadrant sana = creerEncadrant("Sana", "sana.etape@iit.tn");

        // Sarra, encadrée par Ali
        Stagiaire sarra = new Stagiaire();
        sarra.setNom("Sarra");
        sarra.setPrenom("Test");
        sarra.setEmail("sarra.etape@iit.tn");
        stagiaireService.ajouter(sarra);
        stagiaireService.affecterEncadrant(sarra.getId(), ali.getId());

        // Son stage
        Entreprise vermeg = new Entreprise();
        vermeg.setNom("Vermeg");
        entrepriseService.ajouter(vermeg);

        Stage stage = new Stage();
        stage.setSujet("Application web");
        stage.setDateDebut(LocalDate.of(2027, 2, 1));
        stage.setDateFin(LocalDate.of(2027, 6, 30));
        stageService.ajouter(stage, sarra.getId(), vermeg.getId());

        // Une étape
        Etape etape = new Etape();
        etape.setTitre("Analyse");
        etape.setDateLimite(LocalDate.of(2027, 3, 1));
        etapeService.ajouter(etape, stage.getId(), ali.getId());

        // VÉRIFIER : Sana est refusée
        assertThatThrownBy(() -> etapeService.valider(etape.getId(), sana.getId()))
                .isInstanceOf(RegleMetierException.class)
                .hasMessage("Vous n'encadrez pas ce stage");

        // VÉRIFIER : Ali est accepté
        etapeService.valider(etape.getId(), ali.getId());
        assertThat(etape.getStatut()).isEqualTo(StatutEtape.VALIDEE);
    }

    // Évite d'écrire deux fois le même code
    private Encadrant creerEncadrant(String nom, String email) {
        Encadrant encadrant = new Encadrant();
        encadrant.setNom(nom);
        encadrant.setPrenom("Test");
        encadrant.setEmail(email);
        return encadrantService.ajouter(encadrant);
    }
}