package fr.tgv.api.dto;

public record EtapeDto(
        Long idEtape,
        Long idTournee,
        Long idLieu,
        Integer ordre,
        String type
) {
}
