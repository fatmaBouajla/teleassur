package tn.teleassur.sinistre.dto;

import tn.teleassur.sinistre.entities.StatutSinistre;

// Corps de PATCH /api/sinistres/{id}/statut
public record StatutSinistreRequest(StatutSinistre statut) {
}
