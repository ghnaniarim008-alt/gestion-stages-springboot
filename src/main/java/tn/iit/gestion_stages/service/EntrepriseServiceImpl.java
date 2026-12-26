package tn.iit.gestion_stages.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.Entreprise;
import tn.iit.gestion_stages.exception.RegleMetierException;
import tn.iit.gestion_stages.repository.EntrepriseRepository;
import tn.iit.gestion_stages.repository.StageRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class EntrepriseServiceImpl implements EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    @Override
    public Entreprise ajouter(Entreprise entreprise) {
        return entrepriseRepository.save(entreprise);
    }

    @Override
    public List<Entreprise> lister() {
        return entrepriseRepository.findAll();
    }

    @Override
    public Entreprise trouverParId(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Entreprise introuvable"));
    }

    @Override
    public Entreprise modifier(Long id, Entreprise nouvellesInfos) {
        Entreprise entreprise = trouverParId(id);
        entreprise.setNom(nouvellesInfos.getNom());
        entreprise.setAdresse(nouvellesInfos.getAdresse());
        entreprise.setEmail(nouvellesInfos.getEmail());
        entreprise.setTelephone(nouvellesInfos.getTelephone());
        return entrepriseRepository.save(entreprise);
    }

    @Override
    public void supprimer(Long id) {
        Entreprise entreprise = trouverParId(id);

        // Règle : interdit si elle accueille des stages
        if (!stageRepository.findByEntrepriseId(id).isEmpty()) {
            throw new RegleMetierException("Cette entreprise accueille des stages");
        }
        entrepriseRepository.delete(entreprise);
    }
}