package fr.tgv.api.dto;

import java.time.LocalDate;

public record CommandeDto(
        Long idClient,
        LocalDate dateCommande,
        LocalDate datePrevue,
        String etat
) {
}
