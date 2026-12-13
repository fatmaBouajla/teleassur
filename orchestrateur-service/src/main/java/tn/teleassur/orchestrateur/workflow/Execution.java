package tn.teleassur.orchestrateur.workflow;

import java.util.List;

// Trace complete d'un workflow declenche par une alerte
public record Execution(String immatriculation, String gravite, String dateExecution, List<Etape> etapes) {
}
