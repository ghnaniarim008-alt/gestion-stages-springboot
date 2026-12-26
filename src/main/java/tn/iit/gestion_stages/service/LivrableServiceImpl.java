package tn.iit.gestion_stages.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.entity.Livrable;
import tn.iit.gestion_stages.repository.LivrableRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class LivrableServiceImpl implements LivrableService {

    private final LivrableRepository livrableRepository;
    private final StagiaireService stagiaireService;

    @Override
    public Livrable deposer(Livrable livrable, Long stagiaireId) {
        livrable.setStagiaire(stagiaireService.trouverParId(stagiaireId));
        return livrableRepository.save(livrable);
    }

    @Override
    public List<Livrable> listerParStagiaire(Long stagiaireId) {
        return livrableRepository.findByStagiaireId(stagiaireId);
    }
}