package fr.tgv.api.dto;

public record ColisDto(
        Long idColis,
        Integer poidsG,
        Long idTournee,
        Integer positionPile,
        Long idEtape,
        String motifNonLivraison
) {
}
