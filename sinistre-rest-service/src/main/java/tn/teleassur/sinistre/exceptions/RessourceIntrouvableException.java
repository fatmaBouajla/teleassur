package tn.teleassur.sinistre.exceptions;

// Ressource absente : renvoyee en 404 Not Found
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
