package fr.tgv.api.dto;

import java.math.BigDecimal;

public record LieuDto(
        long id,
        String adresse,
        String codePostal,
        String ville,
        BigDecimal latitude,
        BigDecimal longitude,
        long idClient,
        long idPointsDepart,
        long idEtapes) {
}
