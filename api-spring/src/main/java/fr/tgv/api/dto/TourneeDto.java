package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record TourneeDto(
        Long idTournee,
        DateTime dateTournee,
        Long idCamion,
        Long idLivreur,
        Long idPointDepart,
        String etat,
        String algorithme,
        Long distanceTotaleM
) {
}
