package tn.teleassur.dashboard.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Synthese d'un accident : donnees telematiques + contrat + sinistre + depannage
@Entity
@Getter @Setter @NoArgsConstructor
public class FicheAccident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String immatriculation;
    private String nomAssure;
    private String numeroContrat;
    private String formule;
    private Boolean couvert;
    private String numeroDeclaration;
    private Long sinistreId;
    private Long depannageId;
    private String statutDepannage;
    private Double vitesseAvantChoc;
    private Double deceleration;
    private String gravite;
    private Double latitude;
    private Double longitude;
    private String dateAccident;
}
