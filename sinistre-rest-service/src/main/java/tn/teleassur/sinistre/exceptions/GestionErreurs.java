package tn.teleassur.sinistre.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

// Convertit les exceptions metier en reponses JSON {"erreur": ...}
@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> introuvable(RessourceIntrouvableException e) {
        return Map.of("erreur", e.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> regleMetier(RegleMetierException e) {
        return Map.of("erreur", e.getMessage());
    }
}
