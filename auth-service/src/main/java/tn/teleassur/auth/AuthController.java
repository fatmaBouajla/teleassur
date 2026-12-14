package tn.teleassur.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    // Corps JSON attendu par /auth/login
    public record LoginRequest(String username, String password) {
    }

    private final UtilisateursConfig utilisateurs;
    private final JwtService jwtService;

    public AuthController(UtilisateursConfig utilisateurs, JwtService jwtService) {
        this.utilisateurs = utilisateurs;
        this.jwtService = jwtService;
    }

    // Renvoie un JWT si les identifiants sont valides, sinon 401
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest requete) {
        return utilisateurs.verifier(requete.username(), requete.password())
                .<ResponseEntity<Map<String, Object>>>map(u -> ResponseEntity.ok(Map.of(
                        "token", jwtService.creerJeton(u.username(), u.role()),
                        "role", u.role(),
                        "username", u.username(),
                        "expiresIn", jwtService.getExpirationSecondes())))
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("erreur", "Identifiants invalides")));
    }
}
