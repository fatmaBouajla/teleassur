package tn.teleassur.sinistre.services;

import org.springframework.stereotype.Service;
import tn.teleassur.sinistre.entities.Depannage;
import tn.teleassur.sinistre.entities.StatutDepannage;
import tn.teleassur.sinistre.entities.StatutSinistre;
import tn.teleassur.sinistre.exceptions.RegleMetierException;
import tn.teleassur.sinistre.exceptions.RessourceIntrouvableException;
import tn.teleassur.sinistre.repositories.DepannageRepository;
import tn.teleassur.sinistre.repositories.SinistreRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class DepannageService {

    private final DepannageRepository depannageRepository;
    private final SinistreRepository sinistreRepository;

    public DepannageService(DepannageRepository depannageRepository, SinistreRepository sinistreRepository) {
        this.depannageRepository = depannageRepository;
        this.sinistreRepository = sinistreRepository;
    }

    public List<Depannage> lister() {
        return depannageRepository.findAll();
    }

    public Depannage trouver(Long id) {
        return depannageRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Depannage " + id + " introuvable"));
    }

    // Reservation possible uniquement pour un sinistre existant et non clos
    public Depannage reserver(Depannage d) {
        if (d.getSinistreId() == null) {
            throw new RegleMetierException("Le champ sinistreId est obligatoire pour reserver un depannage");
        }
        var sinistre = sinistreRepository.findById(d.getSinistreId())
                .orElseThrow(() -> new RegleMetierException(
                        "Impossible de reserver un depannage : le sinistre " + d.getSinistreId() + " n'existe pas"));
        if (sinistre.getStatut() == StatutSinistre.CLOS) {
            throw new RegleMetierException(
                    "Impossible de reserver un depannage : le sinistre " + d.getSinistreId() + " est CLOS");
        }
        // Seuls les champs utiles sont repris ; statut initial DEMANDE
        Depannage nouveau = Depannage.builder()
                .sinistreId(d.getSinistreId())
                .latitude(d.getLatitude())
                .longitude(d.getLongitude())
                .dateDemande(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))
                .statut(StatutDepannage.DEMANDE)
                .build();
        return depannageRepository.save(nouveau);
    }

    public Depannage changerStatut(Long id, StatutDepannage statut) {
        Depannage existant = trouver(id);
        existant.setStatut(statut);
        return depannageRepository.save(existant);
    }
}
