package tn.teleassur.sinistre.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// Sinistre enregistre suite a un accident detecte
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Sinistre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroDeclaration;
    private String immatriculation;
    private String numeroContrat;
    private LocalDateTime dateAccident;
    private double latitude;
    private double longitude;
    private String gravite;
    // Vrai si une declaration a ete acceptee par le service SOAP
    private boolean couvert;

    @Enumerated(EnumType.STRING)
    private StatutSinistre statut;
}
