package tn.teleassur.dashboard.web;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import tn.teleassur.dashboard.entities.FicheAccident;
import tn.teleassur.dashboard.repositories.FicheAccidentRepository;

import java.util.List;

@Controller
public class FicheAccidentGraphQLController {

    private final FicheAccidentRepository ficheRepository;

    public FicheAccidentGraphQLController(FicheAccidentRepository ficheRepository) {
        this.ficheRepository = ficheRepository;
    }

    @QueryMapping
    // Query fiches : liste filtree par gravite et/ou couverture
    public List<FicheAccident> fiches(@Argument String gravite, @Argument Boolean couvert) {
        return ficheRepository.rechercher(gravite, couvert);
    }

    @QueryMapping
    // Query fiche : une fiche par identifiant (null si absente)
    public FicheAccident fiche(@Argument Long id) {
        return ficheRepository.findById(id).orElse(null);
    }

    @MutationMapping
    // Mutation appelee par l'orchestrateur a la fin du workflow
    public FicheAccident enregistrerFiche(@Argument("input") FicheAccident fiche) {
        // Toujours une creation : l'id est genere par la base
        fiche.setId(null);
        return ficheRepository.save(fiche);
    }
}
