package tn.iit.gestion_stages.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.Encadrant;
import tn.iit.gestion_stages.exception.RegleMetierException;

@SpringBootTest
@Transactional
class EncadrantServiceTest {

    @Autowired
    private EncadrantService encadrantService;

    @Test
    void refuseUnEmailDejaUtilise() {
        // 1. Ali est accepté
        Encadrant ali = new Encadrant();
        ali.setNom("Ali");
        ali.setPrenom("Mohamed");
        ali.setEmail("test.double@iit.tn");
        encadrantService.ajouter(ali);

        // 2. Sami utilise le même email
        Encadrant sami = new Encadrant();
        sami.setNom("Sami");
        sami.setPrenom("Ben");
        sami.setEmail("test.double@iit.tn");

        // 3. Le service doit refuser
        assertThatThrownBy(() -> encadrantService.ajouter(sami))
                .isInstanceOf(RegleMetierException.class)
                .hasMessage("Cet email existe déjà");
    }
}