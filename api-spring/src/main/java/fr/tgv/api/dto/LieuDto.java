package fr.tgv.api.dto;

import java.math.BigDecimal;

public record LieuDto(
        Long id,
        String adresse,
        String codePostal,
        String ville,
        BigDecimal latitude,
        BigDecimal longitude,
        Long idClient,
        Long idPointsDepart,
        Long idEtapes) {
}
