package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record TourneeDto(
        long idTournee,
        LocalDateTime dateTournee,
        long idCamion,
        long idLivreur,
        long idPointDepart,
        String etat,
        String algorithme,
        long distanceTotaleM
) {
}
