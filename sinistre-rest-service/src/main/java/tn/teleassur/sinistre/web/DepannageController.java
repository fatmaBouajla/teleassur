package tn.teleassur.sinistre.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.teleassur.sinistre.dto.StatutDepannageRequest;
import tn.teleassur.sinistre.entities.Depannage;
import tn.teleassur.sinistre.services.DepannageService;

import java.util.List;

// API REST des depannages : /api/depannages
@RestController
@RequestMapping("/api/depannages")
public class DepannageController {

    private final DepannageService depannageService;

    public DepannageController(DepannageService depannageService) {
        this.depannageService = depannageService;
    }

    @GetMapping
    public List<Depannage> lister() {
        return depannageService.lister();
    }

    @GetMapping("/{id}")
    public Depannage trouver(@PathVariable Long id) {
        return depannageService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Depannage reserver(@RequestBody Depannage depannage) {
        return depannageService.reserver(depannage);
    }

    @PatchMapping("/{id}/statut")
    public Depannage changerStatut(@PathVariable Long id, @RequestBody StatutDepannageRequest requete) {
        return depannageService.changerStatut(id, requete.statut());
    }
}
