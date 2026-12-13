package tn.teleassur.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

// Service SOAP (JAX-WS) de gestion des contrats d'assurance
@WebService(serviceName = "ContratAssuranceWS")
public class ContratAssuranceService {

    // Donnees en memoire : contrats indexes par immatriculation
    private final Map<String, ContratInfo> contrats = new ConcurrentHashMap<>();
    private final List<DeclarationSinistre> declarations = new CopyOnWriteArrayList<>();
    private final AtomicInteger sequenceDeclaration = new AtomicInteger(0);

    // Jeu de contrats de demonstration (un contrat suspendu, un sans assistance)
    public ContratAssuranceService() {
        ajouter(new ContratInfo("CTR-2026-0001", "08123456", "Ahmed Ben Salah", "123 TU 4567", "TOUS_RISQUES", true, "ACTIF", "2027-03-31"));
        ajouter(new ContratInfo("CTR-2026-0002", "09234567", "Sarra Trabelsi", "200 TU 1234", "TIERS", true, "ACTIF", "2027-01-15"));
        ajouter(new ContratInfo("CTR-2026-0003", "07345678", "Mohamed Gharbi", "150 TU 9876", "TOUS_RISQUES", false, "ACTIF", "2027-06-30"));
        ajouter(new ContratInfo("CTR-2026-0004", "06456789", "Leila Mansouri", "99 TU 5555", "TIERS", true, "SUSPENDU", "2026-09-30"));
    }

    private void ajouter(ContratInfo contrat) {
        contrats.put(contrat.getImmatriculation(), contrat);
    }

    @WebMethod
    // Retourne le contrat associe a un vehicule, ou une faute SOAP
    public ContratInfo verifierContrat(@WebParam(name = "immatriculation") String immatriculation) throws ContratException {
        ContratInfo contrat = contrats.get(normaliser(immatriculation));
        if (contrat == null) {
            throw new ContratException("Aucun contrat pour l'immatriculation : " + immatriculation);
        }
        return contrat;
    }

    @WebMethod
    // Enregistre une declaration si le contrat est actif et correspond au vehicule
    public DeclarationSinistre declarerSinistre(@WebParam(name = "numeroContrat") String numeroContrat,
                                                @WebParam(name = "immatriculation") String immatriculation,
                                                @WebParam(name = "dateAccident") String dateAccident,
                                                @WebParam(name = "latitude") double latitude,
                                                @WebParam(name = "longitude") double longitude,
                                                @WebParam(name = "gravite") String gravite) throws ContratException {
        ContratInfo contrat = trouverParNumero(numeroContrat);
        if (!contrat.getImmatriculation().equals(normaliser(immatriculation))) {
            throw new ContratException("L'immatriculation " + immatriculation + " ne correspond pas au contrat " + numeroContrat);
        }
        if (!"ACTIF".equals(contrat.getStatut())) {
            throw new ContratException("Contrat " + numeroContrat + " suspendu : declaration refusee");
        }
        // Tous risques : dommages pris en charge a 100 %, tiers : 0 %
        int taux = "TOUS_RISQUES".equals(contrat.getFormule()) ? 100 : 0;
        String numero = String.format("DS-2026-%06d", sequenceDeclaration.incrementAndGet());
        DeclarationSinistre declaration = new DeclarationSinistre(numero, numeroContrat, contrat.getImmatriculation(),
                dateAccident, latitude, longitude, gravite,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString(), taux > 0, taux);
        declarations.add(declaration);
        return declaration;
    }

    @WebMethod
    // Liste les declarations d'un contrat existant
    public List<DeclarationSinistre> consulterHistoriqueSinistres(@WebParam(name = "numeroContrat") String numeroContrat) throws ContratException {
        trouverParNumero(numeroContrat);
        return declarations.stream()
                .filter(d -> d.getNumeroContrat().equals(numeroContrat))
                .toList();
    }

    private ContratInfo trouverParNumero(String numeroContrat) throws ContratException {
        return contrats.values().stream()
                .filter(c -> c.getNumeroContrat().equals(numeroContrat))
                .findFirst()
                .orElseThrow(() -> new ContratException("Contrat inconnu : " + numeroContrat));
    }

    // Uniformise la saisie : espaces multiples reduits, majuscules
    private String normaliser(String immatriculation) {
        return immatriculation == null ? "" : immatriculation.trim().replaceAll("\\s+", " ").toUpperCase();
    }
}
