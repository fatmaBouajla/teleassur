package tn.teleassur.orchestrateur.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

// Client GraphQL minimal : envoie la mutation via HTTP POST
@Component
public class DashboardGraphQLClient {

    private static final String MUTATION =
            "mutation($input: FicheInput!) { enregistrerFiche(input: $input) { id } }";

    private final RestClient restClient;
    private final String urlGraphql;

    public DashboardGraphQLClient(RestClient.Builder builder, @Value("${services.graphql.url}") String urlGraphql) {
        this.restClient = builder.build();
        this.urlGraphql = urlGraphql;
    }

    @SuppressWarnings("unchecked")
    public Object enregistrerFiche(Map<String, Object> input) {
        Map<String, Object> reponse = restClient.post()
                .uri(urlGraphql)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("query", MUTATION, "variables", Map.of("input", input)))
                .retrieve()
                .body(Map.class);
        // GraphQL repond 200 meme en cas d'erreur : verifier le champ errors
        if (reponse == null || reponse.get("errors") != null) {
            throw new IllegalStateException("Erreur GraphQL : " + (reponse == null ? "reponse vide" : reponse.get("errors")));
        }
        Map<String, Object> data = (Map<String, Object>) reponse.get("data");
        Map<String, Object> fiche = (Map<String, Object>) data.get("enregistrerFiche");
        return fiche.get("id");
    }
}
