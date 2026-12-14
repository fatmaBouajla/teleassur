package tn.teleassur.sinistre.services;

import org.springframework.stereotype.Service;
import tn.teleassur.sinistre.entities.Sinistre;
import tn.teleassur.sinistre.entities.StatutSinistre;
import tn.teleassur.sinistre.exceptions.RessourceIntrouvableException;
import tn.teleassur.sinistre.repositories.SinistreRepository;

import java.util.List;

@Service
public class SinistreService {

    private final SinistreRepository sinistreRepository;

    public SinistreService(SinistreRepository sinistreRepository) {
        this.sinistreRepository = sinistreRepository;
    }

    public List<Sinistre> lister() {
        return sinistreRepository.findAll();
    }

    public Sinistre trouver(Long id) {
        return sinistreRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Sinistre " + id + " introuvable"));
    }

    // Copie les champs recus (id ignore) ; tout nouveau sinistre est OUVERT
    public Sinistre creer(Sinistre s) {
        Sinistre nouveau = Sinistre.builder()
                .numeroDeclaration(s.getNumeroDeclaration())
                .immatriculation(s.getImmatriculation())
                .numeroContrat(s.getNumeroContrat())
                .dateAccident(s.getDateAccident())
                .latitude(s.getLatitude())
                .longitude(s.getLongitude())
                .gravite(s.getGravite())
                .couvert(s.isCouvert())
                .statut(StatutSinistre.OUVERT)
                .build();
        return sinistreRepository.save(nouveau);
    }

    // Mise a jour complete ; le statut n'est modifie que s'il est fourni
    public Sinistre modifier(Long id, Sinistre s) {
        Sinistre existant = trouver(id);
        existant.setNumeroDeclaration(s.getNumeroDeclaration());
        existant.setImmatriculation(s.getImmatriculation());
        existant.setNumeroContrat(s.getNumeroContrat());
        existant.setDateAccident(s.getDateAccident());
        existant.setLatitude(s.getLatitude());
        existant.setLongitude(s.getLongitude());
        existant.setGravite(s.getGravite());
        existant.setCouvert(s.isCouvert());
        if (s.getStatut() != null) {
            existant.setStatut(s.getStatut());
        }
        return sinistreRepository.save(existant);
    }

    public Sinistre changerStatut(Long id, StatutSinistre statut) {
        Sinistre existant = trouver(id);
        existant.setStatut(statut);
        return sinistreRepository.save(existant);
    }

    public void supprimer(Long id) {
        sinistreRepository.delete(trouver(id));
    }
}
