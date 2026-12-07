package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record CommandeDto(
        long idCommande,
        long idClient,
        LocalDateTime dateCommande,
        LocalDateTime datePrevue,
        String etat
) {
}
