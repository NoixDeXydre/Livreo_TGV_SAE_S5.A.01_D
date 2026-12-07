package fr.tgv.api.dto;

public record ClientDto(
        long id,
        String nom,
        String prenom,
        String telephone,
        String email,
        Long idLieu,
        Boolean actif
) {
}
