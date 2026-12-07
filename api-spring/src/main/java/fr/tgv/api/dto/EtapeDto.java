package fr.tgv.api.dto;

public record EtapeDto(
        long idEtape,
        long idTournee,
        long idLieu,
        int ordre,
        String type
) {
}
