package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record CommandeDto(
        Long idCommande,
        Long idClient,
        DateTime dateCommande,
        DateTime datePrevue,
        String etat
) {
}
