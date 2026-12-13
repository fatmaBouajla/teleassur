package tn.teleassur.orchestrateur.clients;

// Representation d'un sinistre echangee avec le service REST
public record SinistreDto(Long id, String numeroDeclaration, String immatriculation, String numeroContrat,
                          String dateAccident, double latitude, double longitude, String gravite,
                          boolean couvert, String statut) {
}
