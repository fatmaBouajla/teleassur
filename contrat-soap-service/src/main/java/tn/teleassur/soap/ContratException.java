package tn.teleassur.soap;

// Exception metier convertie en faute SOAP par JAX-WS
public class ContratException extends Exception {

    public ContratException(String message) {
        super(message);
    }
}
