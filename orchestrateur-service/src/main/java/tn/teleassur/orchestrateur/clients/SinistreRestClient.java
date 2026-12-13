package tn.teleassur.orchestrateur.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

// Client REST declaratif (OpenFeign) vers le service des sinistres
@FeignClient(name = "sinistre-service", url = "${services.sinistre.url}")
public interface SinistreRestClient {

    @PostMapping("/api/sinistres")
    SinistreDto creerSinistre(@RequestBody SinistreDto sinistre);

    @PostMapping("/api/depannages")
    DepannageDto reserverDepannage(@RequestBody DepannageDto depannage);
}
