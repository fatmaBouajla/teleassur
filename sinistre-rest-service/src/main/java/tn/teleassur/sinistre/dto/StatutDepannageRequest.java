package tn.teleassur.sinistre.dto;

import tn.teleassur.sinistre.entities.StatutDepannage;

// Corps de PATCH /api/depannages/{id}/statut
public record StatutDepannageRequest(StatutDepannage statut) {
}
