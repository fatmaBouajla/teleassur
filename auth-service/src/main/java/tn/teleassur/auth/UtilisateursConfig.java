package tn.teleassur.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

// Utilisateurs de demonstration, definis par configuration (variables d'environnement)
@Component
public class UtilisateursConfig {

    public record Utilisateur(String username, String password, String role) {
    }

    private final List<Utilisateur> utilisateurs;

    public UtilisateursConfig(@Value("${auth.gestionnaire.username}") String gestionnaireNom,
                              @Value("${auth.gestionnaire.password}") String gestionnaireMdp,
                              @Value("${auth.assure.username}") String assureNom,
                              @Value("${auth.assure.password}") String assureMdp) {
        this.utilisateurs = List.of(
                new Utilisateur(gestionnaireNom, gestionnaireMdp, "GESTIONNAIRE"),
                new Utilisateur(assureNom, assureMdp, "ASSURE"));
    }

    // Retourne l'utilisateur si le couple identifiant / mot de passe correspond
    public Optional<Utilisateur> verifier(String username, String password) {
        return utilisateurs.stream()
                .filter(u -> u.username().equals(username) && u.password().equals(password))
                .findFirst();
    }
}
