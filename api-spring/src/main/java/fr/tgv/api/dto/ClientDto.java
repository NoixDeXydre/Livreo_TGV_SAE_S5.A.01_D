package fr.tgv.api.dto;

public record ClientDto(
        long idClient,
        String nom,
        String prenom,
        String telephone,
        String email,
        long idLieu,
        boolean actif
) {
}
