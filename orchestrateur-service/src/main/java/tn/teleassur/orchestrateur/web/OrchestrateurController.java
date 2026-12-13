package tn.teleassur.orchestrateur.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.teleassur.orchestrateur.soap.ContratAssuranceService;
import tn.teleassur.orchestrateur.soap.ContratException_Exception;
import tn.teleassur.orchestrateur.workflow.Execution;
import tn.teleassur.orchestrateur.workflow.JournalExecutions;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orchestrateur")
public class OrchestrateurController {

    private final JournalExecutions journal;
    private final ContratAssuranceService contratSoap;

    public OrchestrateurController(JournalExecutions journal, ContratAssuranceService contratSoap) {
        this.journal = journal;
        this.contratSoap = contratSoap;
    }

    // Historique des workflows executes (affiche dans le tableau de bord)
    @GetMapping("/executions")
    public List<Execution> executions() {
        return journal.lister();
    }

    // Expose en REST la verification de contrat SOAP pour le client web
    @GetMapping("/contrats/{immatriculation}")
    public ResponseEntity<Object> verifierContrat(@PathVariable String immatriculation) {
        try {
            return ResponseEntity.ok(contratSoap.verifierContrat(immatriculation));
        } catch (ContratException_Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erreur", e.getMessage()));
        }
    }
}
