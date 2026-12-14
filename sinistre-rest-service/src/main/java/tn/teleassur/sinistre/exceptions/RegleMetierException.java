package tn.teleassur.sinistre.exceptions;

// Regle metier violee : renvoyee en 409 Conflict
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
