package fr.tgv.api.dto;

public record ColisDto(
        long idColis,
        long idCommande,
        int poidsG,
        long idTournee,
        int positionPile,
        long idEtape,
        String motifNonLivraison
) {
}
