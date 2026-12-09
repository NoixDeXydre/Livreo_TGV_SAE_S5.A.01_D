package fr.tgv.api.dto;

public record ClientDto(
        Long idClient,
        String nom,
        String prenom,
        String telephone,
        String email,
        Long idLieu,
        Boolean actif
) {
}
