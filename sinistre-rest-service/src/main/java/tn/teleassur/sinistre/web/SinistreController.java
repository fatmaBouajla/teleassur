package tn.teleassur.sinistre.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.teleassur.sinistre.dto.StatutSinistreRequest;
import tn.teleassur.sinistre.entities.Sinistre;
import tn.teleassur.sinistre.services.SinistreService;

import java.util.List;

// API REST CRUD des sinistres : /api/sinistres
@RestController
@RequestMapping("/api/sinistres")
public class SinistreController {

    private final SinistreService sinistreService;

    public SinistreController(SinistreService sinistreService) {
        this.sinistreService = sinistreService;
    }

    @GetMapping
    public List<Sinistre> lister() {
        return sinistreService.lister();
    }

    @GetMapping("/{id}")
    public Sinistre trouver(@PathVariable Long id) {
        return sinistreService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sinistre creer(@RequestBody Sinistre sinistre) {
        return sinistreService.creer(sinistre);
    }

    @PutMapping("/{id}")
    public Sinistre modifier(@PathVariable Long id, @RequestBody Sinistre sinistre) {
        return sinistreService.modifier(id, sinistre);
    }

    @PatchMapping("/{id}/statut")
    public Sinistre changerStatut(@PathVariable Long id, @RequestBody StatutSinistreRequest requete) {
        return sinistreService.changerStatut(id, requete.statut());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        sinistreService.supprimer(id);
    }
}
