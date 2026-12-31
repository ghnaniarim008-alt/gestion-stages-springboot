package tn.iit.gestion_stages.controller.rest;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.iit.gestion_stages.dto.ErreurDTO;
import tn.iit.gestion_stages.exception.RegleMetierException;

// Transforme les exceptions en réponses JSON, pour ce paquetage seulement :
// les pages Thymeleaf gardent leur propre gestion des erreurs
@RestControllerAdvice(basePackageClasses = ApiExceptionHandler.class)
public class ApiExceptionHandler {

    // Un champ du DTO ne respecte pas @NotBlank, @Email... : 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDTO> champsInvalides(MethodArgumentNotValidException e) {
        Map<String, String> champs = new LinkedHashMap<>();
        for (FieldError erreur : e.getBindingResult().getFieldErrors()) {
            champs.putIfAbsent(erreur.getField(), erreur.getDefaultMessage());
        }
        return reponse(HttpStatus.BAD_REQUEST, "Données invalides", champs);
    }

    // JSON mal écrit, ou id qui n'est pas un nombre : 400
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErreurDTO> requeteIllisible(Exception e) {
        return reponse(HttpStatus.BAD_REQUEST, "Requête mal formée", Map.of());
    }

    // Les services lancent une seule exception : le message distingue
    // l'élément absent (404) de la règle métier non respectée (409)
    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurDTO> regleMetier(RegleMetierException e) {
        String message = e.getMessage();
        boolean absent = message.endsWith("introuvable") || message.endsWith("n'a pas de stage");
        return reponse(absent ? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT, message, Map.of());
    }

    // La base est arrêtée : 503, l'API reste en marche et repart avec elle
    @ExceptionHandler({DataAccessResourceFailureException.class, CannotCreateTransactionException.class})
    public ResponseEntity<ErreurDTO> baseArretee(Exception e) {
        return reponse(HttpStatus.SERVICE_UNAVAILABLE, "La base de données ne répond pas", Map.of());
    }

    private ResponseEntity<ErreurDTO> reponse(HttpStatus statut, String message, Map<String, String> champs) {
        return ResponseEntity.status(statut).body(new ErreurDTO(statut.value(), message, champs));
    }
}
