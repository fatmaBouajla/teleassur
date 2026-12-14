package tn.teleassur.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

// Filtre global : verifie le JWT et le role avant de router chaque requete
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private final SecretKey cle;

    public JwtAuthFilter(@Value("${jwt.secret}") String secret) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        HttpMethod methode = exchange.getRequest().getMethod();
        String chemin = exchange.getRequest().getPath().value();

        // Routes publiques : pre-vol CORS, login, WSDL SOAP et supervision
        if (methode == HttpMethod.OPTIONS || chemin.startsWith("/auth/")
                || chemin.startsWith("/ws/") || chemin.startsWith("/actuator/")) {
            return chain.filter(exchange);
        }

        // Le jeton doit etre transmis sous la forme "Authorization: Bearer <jwt>"
        String entete = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (entete == null || !entete.startsWith("Bearer ")) {
            return refuser(exchange, HttpStatus.UNAUTHORIZED, "Jeton absent : connectez-vous");
        }
        String role;
        try {
            // Verifie signature + expiration, puis lit le role
            Claims claims = Jwts.parser().verifyWith(cle).build()
                    .parseSignedClaims(entete.substring(7)).getPayload();
            role = claims.get("role", String.class);
        } catch (JwtException | IllegalArgumentException e) {
            return refuser(exchange, HttpStatus.UNAUTHORIZED, "Jeton invalide ou expire");
        }

        if (!estAutorise(role, methode, chemin)) {
            return refuser(exchange, HttpStatus.FORBIDDEN, "Acces refuse pour votre role");
        }

        return chain.filter(exchange);
    }

    // GESTIONNAIRE : tout ; ASSURE : lecture des sinistres et verification de contrat
    private boolean estAutorise(String role, HttpMethod methode, String chemin) {
        if ("GESTIONNAIRE".equals(role)) {
            return true;
        }
        if ("ASSURE".equals(role)) {
            boolean lectureSinistres = chemin.equals("/api/sinistres") || chemin.startsWith("/api/sinistres/");
            boolean verificationContrat = chemin.startsWith("/api/orchestrateur/contrats/");
            return methode == HttpMethod.GET && (lectureSinistres || verificationContrat);
        }
        return false;
    }

    // Repond directement en JSON sans transmettre la requete au service
    private Mono<Void> refuser(ServerWebExchange exchange, HttpStatus statut, String message) {
        ServerHttpResponse reponse = exchange.getResponse();
        reponse.setStatusCode(statut);
        reponse.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] corps = ("{\"erreur\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        return reponse.writeWith(Mono.just(reponse.bufferFactory().wrap(corps)));
    }

    @Override
    // Ordre negatif : execute avant les filtres de routage
    public int getOrder() {
        return -1;
    }
}
