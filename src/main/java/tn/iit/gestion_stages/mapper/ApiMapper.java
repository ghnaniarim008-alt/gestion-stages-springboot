package tn.iit.gestion_stages.mapper;

import tn.iit.gestion_stages.dto.EncadrantDTO;
import tn.iit.gestion_stages.dto.EntrepriseDTO;
import tn.iit.gestion_stages.dto.EtapeDTO;
import tn.iit.gestion_stages.dto.LivrableDTO;
import tn.iit.gestion_stages.dto.ObservationDTO;
import tn.iit.gestion_stages.dto.ReunionDTO;
import tn.iit.gestion_stages.dto.StageDTO;
import tn.iit.gestion_stages.dto.StagiaireDTO;
import tn.iit.gestion_stages.entity.Encadrant;
import tn.iit.gestion_stages.entity.Entreprise;
import tn.iit.gestion_stages.entity.Etape;
import tn.iit.gestion_stages.entity.Livrable;
import tn.iit.gestion_stages.entity.Observation;
import tn.iit.gestion_stages.entity.Reunion;
import tn.iit.gestion_stages.entity.Stage;
import tn.iit.gestion_stages.entity.Stagiaire;

// Convertit les entités JPA en DTO (réponses) et les DTO en entités (requêtes)
public final class ApiMapper {

    private ApiMapper() {
        // Classe utilitaire : que des méthodes statiques
    }

    public static EncadrantDTO versDTO(Encadrant encadrant) {
        return new EncadrantDTO(encadrant.getId(), encadrant.getNom(), encadrant.getPrenom(), encadrant.getEmail(), encadrant.getSpecialite());
    }

    public static Encadrant versEntite(EncadrantDTO dto) {
        Encadrant encadrant = new Encadrant();
        encadrant.setNom(dto.nom());
        encadrant.setPrenom(dto.prenom());
        encadrant.setEmail(dto.email());
        encadrant.setSpecialite(dto.specialite());
        return encadrant;
    }

    public static EntrepriseDTO versDTO(Entreprise entreprise) {
        return new EntrepriseDTO(entreprise.getId(), entreprise.getNom(), entreprise.getAdresse(), entreprise.getEmail(), entreprise.getTelephone());
    }

    public static Entreprise versEntite(EntrepriseDTO dto) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(dto.nom());
        entreprise.setAdresse(dto.adresse());
        entreprise.setEmail(dto.email());
        entreprise.setTelephone(dto.telephone());
        return entreprise;
    }

    public static StagiaireDTO versDTO(Stagiaire stagiaire) {
        Encadrant encadrant = stagiaire.getEncadrant(); // null si pas encore affecté
        return new StagiaireDTO(stagiaire.getId(), stagiaire.getNom(), stagiaire.getPrenom(),
                stagiaire.getEmail(), stagiaire.getClasse(),
                encadrant == null ? null : encadrant.getId(),
                nomComplet(encadrant));
    }

    public static Stagiaire versEntite(StagiaireDTO dto) {
        Stagiaire stagiaire = new Stagiaire();
        stagiaire.setNom(dto.nom());
        stagiaire.setPrenom(dto.prenom());
        stagiaire.setEmail(dto.email());
        stagiaire.setClasse(dto.classe());
        return stagiaire;
    }

    public static StageDTO versDTO(Stage stage) {
        Stagiaire stagiaire = stage.getStagiaire();
        Entreprise entreprise = stage.getEntreprise();
        return new StageDTO(stage.getId(), stage.getSujet(), stage.getDateDebut(), stage.getDateFin(),
                stage.getAvancement(),
                stagiaire.getId(), stagiaire.getPrenom() + " " + stagiaire.getNom(),
                entreprise.getId(), entreprise.getNom(),
                nomComplet(stagiaire.getEncadrant()));
    }

    public static Stage versEntite(StageDTO dto) {
        Stage stage = new Stage();
        stage.setSujet(dto.sujet());
        stage.setDateDebut(dto.dateDebut());
        stage.setDateFin(dto.dateFin());
        return stage;
    }

    public static EtapeDTO versDTO(Etape etape) {
        return new EtapeDTO(etape.getId(), etape.getTitre(), etape.getDateLimite(), etape.getStatut());
    }

    public static Etape versEntite(EtapeDTO dto) {
        Etape etape = new Etape();
        etape.setTitre(dto.titre());
        etape.setDateLimite(dto.dateLimite());
        return etape;
    }

    public static ReunionDTO versDTO(Reunion reunion) {
        return new ReunionDTO(reunion.getId(), reunion.getDateHeure(), reunion.getLieu(), reunion.getCompteRendu());
    }

    public static Reunion versEntite(ReunionDTO dto) {
        Reunion reunion = new Reunion();
        reunion.setDateHeure(dto.dateHeure());
        reunion.setLieu(dto.lieu());
        reunion.setCompteRendu(dto.compteRendu());
        return reunion;
    }

    public static ObservationDTO versDTO(Observation observation) {
        return new ObservationDTO(observation.getId(), observation.getTexte(),
                observation.getRecommandation(), observation.getDate());
    }

    public static Observation versEntite(ObservationDTO dto) {
        Observation observation = new Observation();
        observation.setTexte(dto.texte());
        observation.setRecommandation(dto.recommandation());
        return observation;
    }

    public static LivrableDTO versDTO(Livrable livrable) {
        return new LivrableDTO(livrable.getId(), livrable.getTitre(), livrable.getLien(), livrable.getDateDepot());
    }

    public static Livrable versEntite(LivrableDTO dto) {
        Livrable livrable = new Livrable();
        livrable.setTitre(dto.titre());
        livrable.setLien(dto.lien());
        return livrable;
    }

    private static String nomComplet(Encadrant encadrant) {
        return encadrant == null ? null : encadrant.getPrenom() + " " + encadrant.getNom();
    }
}
