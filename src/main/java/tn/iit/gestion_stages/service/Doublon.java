package tn.iit.gestion_stages.service;

import java.sql.SQLException;
import org.springframework.dao.DataIntegrityViolationException;
import tn.iit.gestion_stages.exception.RegleMetierException;

// Traduit un doublon refusé par la base en message clair
final class Doublon {

    // Code PostgreSQL d'une contrainte d'unicité non respectée
    private static final String CODE_DOUBLON = "23505";

    private Doublon() {
    }

    static RuntimeException traduire(DataIntegrityViolationException e, String message) {
        if (e.getMostSpecificCause() instanceof SQLException sql
                && CODE_DOUBLON.equals(sql.getSQLState())) {
            return new RegleMetierException(message);
        }
        // Autre problème : on garde l'erreur d'origine
        return e;
    }
}
