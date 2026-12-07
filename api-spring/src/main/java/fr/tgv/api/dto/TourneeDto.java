package fr.tgv.api.dto;

import java.time.LocalDate;

public record TourneeDto(
        LocalDate dateTournee,
        Long idCamion,
        Long idLivreur,
        Long idPointDepart,
        String etat,
        String algorithme,
        Integer distanceTotaleM
) {
}
