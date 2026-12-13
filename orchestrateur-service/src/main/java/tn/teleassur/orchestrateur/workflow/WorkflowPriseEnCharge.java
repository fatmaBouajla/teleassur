package tn.teleassur.orchestrateur.workflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.teleassur.orchestrateur.clients.DashboardGraphQLClient;
import tn.teleassur.orchestrateur.clients.DepannageDto;
import tn.teleassur.orchestrateur.clients.SinistreDto;
import tn.teleassur.orchestrateur.clients.SinistreRestClient;
import tn.teleassur.orchestrateur.soap.ContratAssuranceService;
import tn.teleassur.orchestrateur.soap.ContratInfo;
import tn.teleassur.orchestrateur.soap.DeclarationSinistre;
import tn.teleassur.telematique.stub.Telematique.AlerteAccident;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Workflow de prise en charge d'un accident ; une etape en echec n'interrompt pas les suivantes
@Service
public class WorkflowPriseEnCharge {

    private static final Logger log = LoggerFactory.getLogger(WorkflowPriseEnCharge.class);

    private final ContratAssuranceService contratSoap;
    private final SinistreRestClient sinistreRest;
    private final DashboardGraphQLClient dashboardGraphQL;
    private final JournalExecutions journal;

    public WorkflowPriseEnCharge(ContratAssuranceService contratSoap, SinistreRestClient sinistreRest,
                                 DashboardGraphQLClient dashboardGraphQL, JournalExecutions journal) {
        this.contratSoap = contratSoap;
        this.sinistreRest = sinistreRest;
        this.dashboardGraphQL = dashboardGraphQL;
        this.journal = journal;
    }

    public void traiter(AlerteAccident alerte) {
        String immat = alerte.getImmatriculation();
        String dateAccident = LocalDateTime.ofInstant(Instant.ofEpochMilli(alerte.getTimestamp()), ZoneId.systemDefault())
                .truncatedTo(ChronoUnit.SECONDS).toString();
        List<Etape> etapes = new ArrayList<>();
        log.info("Alerte {} recue pour {} : debut du workflow", alerte.getGravite(), immat);

        // Etape 1 : verification du contrat du vehicule (SOAP)
        ContratInfo contrat = null;
        try {
            contrat = contratSoap.verifierContrat(immat);
            etapes.add(Etape.ok("1. SOAP verifierContrat", contrat.getNumeroContrat() + " - " + contrat.getFormule()
                    + " - " + contrat.getStatut() + " - assistance : " + (contrat.isGarantieAssistance() ? "oui" : "non")));
        } catch (Exception e) {
            etapes.add(Etape.erreur("1. SOAP verifierContrat", e.getMessage()));
        }
        boolean actif = contrat != null && "ACTIF".equals(contrat.getStatut());

        // Etape 2 : declaration du sinistre, seulement si le contrat est actif (SOAP)
        DeclarationSinistre declaration = null;
        if (!actif) {
            etapes.add(Etape.ignoree("2. SOAP declarerSinistre",
                    contrat == null ? "contrat introuvable" : "contrat " + contrat.getStatut()));
        } else {
            try {
                declaration = contratSoap.declarerSinistre(contrat.getNumeroContrat(), immat, dateAccident,
                        alerte.getLatitude(), alerte.getLongitude(), alerte.getGravite());
                etapes.add(Etape.ok("2. SOAP declarerSinistre", declaration.getNumeroDeclaration()
                        + " - prise en charge des dommages : " + declaration.getTauxPriseEnCharge() + " %"));
            } catch (Exception e) {
                etapes.add(Etape.erreur("2. SOAP declarerSinistre", e.getMessage()));
            }
        }
        boolean couvert = declaration != null;

        // Etape 3 : creation du sinistre, couvert ou non (REST)
        SinistreDto sinistre = null;
        try {
            sinistre = sinistreRest.creerSinistre(new SinistreDto(null,
                    couvert ? declaration.getNumeroDeclaration() : null, immat,
                    contrat != null ? contrat.getNumeroContrat() : null, dateAccident,
                    alerte.getLatitude(), alerte.getLongitude(), alerte.getGravite(), couvert, null));
            etapes.add(Etape.ok("3. REST POST /api/sinistres",
                    "sinistre n°" + sinistre.id() + (couvert ? " couvert" : " NON couvert")));
        } catch (Exception e) {
            etapes.add(Etape.erreur("3. REST POST /api/sinistres", e.getMessage()));
        }

        // Etape 4 : reservation d'un depannage si contrat actif avec garantie assistance (REST)
        DepannageDto depannage = null;
        if (!actif || !contrat.isGarantieAssistance()) {
            etapes.add(Etape.ignoree("4. REST POST /api/depannages",
                    !actif ? "contrat non actif" : "pas de garantie assistance"));
        } else if (sinistre == null) {
            etapes.add(Etape.ignoree("4. REST POST /api/depannages", "aucun sinistre cree a l'etape 3"));
        } else {
            try {
                depannage = sinistreRest.reserverDepannage(new DepannageDto(null, sinistre.id(),
                        alerte.getLatitude(), alerte.getLongitude(), null, null));
                etapes.add(Etape.ok("4. REST POST /api/depannages",
                        "depannage n°" + depannage.id() + " - " + depannage.statut()));
            } catch (Exception e) {
                etapes.add(Etape.erreur("4. REST POST /api/depannages", e.getMessage()));
            }
        }

        try {
            // Etape 5 : enregistrement de la fiche de synthese (GraphQL)
            Map<String, Object> fiche = new HashMap<>();
            fiche.put("immatriculation", immat);
            fiche.put("nomAssure", contrat != null ? contrat.getNomAssure() : null);
            fiche.put("numeroContrat", contrat != null ? contrat.getNumeroContrat() : null);
            fiche.put("formule", contrat != null ? contrat.getFormule() : null);
            fiche.put("couvert", couvert);
            fiche.put("numeroDeclaration", couvert ? declaration.getNumeroDeclaration() : null);
            fiche.put("sinistreId", sinistre != null ? sinistre.id() : null);
            fiche.put("depannageId", depannage != null ? depannage.id() : null);
            fiche.put("statutDepannage", depannage != null ? depannage.statut() : null);
            fiche.put("vitesseAvantChoc", alerte.getVitesseAvantChoc());
            fiche.put("deceleration", alerte.getDeceleration());
            fiche.put("gravite", alerte.getGravite());
            fiche.put("latitude", alerte.getLatitude());
            fiche.put("longitude", alerte.getLongitude());
            fiche.put("dateAccident", dateAccident);
            Object idFiche = dashboardGraphQL.enregistrerFiche(fiche);
            etapes.add(Etape.ok("5. GraphQL enregistrerFiche", "fiche n°" + idFiche));
        } catch (Exception e) {
            etapes.add(Etape.erreur("5. GraphQL enregistrerFiche", e.getMessage()));
        }

        // Trace consultable via /api/orchestrateur/executions
        journal.ajouter(new Execution(immat, alerte.getGravite(),
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString(), etapes));
        etapes.forEach(e -> log.info("  {} -> {} ({})", e.nom(), e.resultat(), e.message()));
    }
}
