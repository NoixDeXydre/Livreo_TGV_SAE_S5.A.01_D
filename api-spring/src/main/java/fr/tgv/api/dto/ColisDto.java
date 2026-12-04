package fr.tgv.api.dto;

public record ColisDto(
        Integer poidsG,
        Long idTournee,
        Integer positionPile,
        Long idEtape,
        String motifNonLivraison
) {
}
