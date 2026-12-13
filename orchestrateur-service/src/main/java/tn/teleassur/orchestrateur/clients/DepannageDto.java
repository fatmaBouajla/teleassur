package tn.teleassur.orchestrateur.clients;

// Representation d'un depannage echangee avec le service REST
public record DepannageDto(Long id, Long sinistreId, double latitude, double longitude,
                           String dateDemande, String statut) {
}
