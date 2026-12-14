package tn.teleassur.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

// Generation des JWT signes en HS256 (meme secret que la gateway)
@Service
public class JwtService {

    private final SecretKey cle;
    private final long expirationSecondes;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-secondes}") long expirationSecondes) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationSecondes = expirationSecondes;
    }

    public long getExpirationSecondes() {
        return expirationSecondes;
    }

    // Jeton contenant l'utilisateur (subject), son role et sa date d'expiration
    public String creerJeton(String username, String role) {
        Date maintenant = new Date();
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(maintenant)
                .expiration(new Date(maintenant.getTime() + expirationSecondes * 1000))
                .signWith(cle, Jwts.SIG.HS256)
                .compact();
    }
}
