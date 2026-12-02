package fr.tgv.api.dto;

/**
 * Corps des requêtes de création / modification d'un colis.
 */
public record ColisRequest(
        Long idCommande,
        Integer poidsG,
        Long idTournee,
        Integer positionPile,
        Long idEtape,
        String motifNonLivraison
) {
}
