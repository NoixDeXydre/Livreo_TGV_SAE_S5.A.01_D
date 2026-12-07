package fr.tgv.api.dto;

import java.time.LocalDate;

public record CommandeDto(
        Long idCommande,
        Long idClient,
        LocalDate dateCommande,
        LocalDate datePrevue,
        String etat
) {
}
