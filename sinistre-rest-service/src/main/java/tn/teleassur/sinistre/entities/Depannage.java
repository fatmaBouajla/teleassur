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

// Demande de depannage rattachee a un sinistre
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Depannage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sinistreId;
    private double latitude;
    private double longitude;
    private LocalDateTime dateDemande;

    @Enumerated(EnumType.STRING)
    private StatutDepannage statut;
}
