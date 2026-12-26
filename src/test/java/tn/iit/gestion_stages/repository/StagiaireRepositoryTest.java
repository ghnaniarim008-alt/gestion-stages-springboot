package tn.iit.gestion_stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import tn.iit.gestion_stages.entity.Encadrant;
import tn.iit.gestion_stages.entity.Stagiaire;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class StagiaireRepositoryTest {

    @Autowired
    private StagiaireRepository stagiaireRepository;

    @Autowired
    private EncadrantRepository encadrantRepository;

    @Test
    void trouveSeulementLesStagiairesDeLEncadrant() {
        // Préparer
        Encadrant ali = new Encadrant();
        ali.setNom("Ali");
        ali.setPrenom("Mohamed");
        ali.setEmail("ali.test@iit.tn");
        encadrantRepository.save(ali);

        Stagiaire sarra = new Stagiaire();
        sarra.setNom("Sarra");
        sarra.setPrenom("Ben");
        sarra.setEmail("sarra.test@iit.tn");
        sarra.setEncadrant(ali);
        stagiaireRepository.save(sarra);

        Stagiaire ines = new Stagiaire();   // sans encadrant
        ines.setNom("Ines");
        ines.setPrenom("Tounsi");
        ines.setEmail("ines.test@iit.tn");
        stagiaireRepository.save(ines);

        // Agir
        List<Stagiaire> resultat = stagiaireRepository.findByEncadrantId(ali.getId());

        // Vérifier
        assertThat(resultat).hasSize(1);
        assertThat(resultat.get(0).getNom()).isEqualTo("Sarra");
    }
}