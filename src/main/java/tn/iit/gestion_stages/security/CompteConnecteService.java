package tn.iit.gestion_stages.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestion_stages.repository.UtilisateurRepository;
import tn.iit.gestion_stages.service.UtilisateurServiceImpl;

// Spring Security l'appelle à la connexion pour trouver le compte par son email
@Service
@RequiredArgsConstructor
public class CompteConnecteService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    @Transactional(readOnly = true)
    public CompteConnecte loadUserByUsername(String email) {
        return utilisateurRepository.findByEmail(UtilisateurServiceImpl.normaliser(email))
                .map(CompteConnecte::new)
                .orElseThrow(() -> new UsernameNotFoundException("Compte introuvable"));
    }
}
