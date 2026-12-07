package fr.tgv.api.dto;

import java.time.LocalDate;

public record TourneeDto(
        long idTournee,
        LocalDate dateTournee,
        long idCamion,
        long idLivreur,
        long idPointDepart,
        String etat,
        String algorithme,
        long distanceTotaleM
) {
}
