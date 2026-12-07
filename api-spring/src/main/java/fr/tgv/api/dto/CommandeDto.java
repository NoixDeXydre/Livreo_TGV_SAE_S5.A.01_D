package fr.tgv.api.dto;

import java.time.LocalDate;

public record CommandeDto(
        long idCommande,
        long idClient,
        LocalDate dateCommande,
        LocalDate datePrevue,
        String etat
) {
}
