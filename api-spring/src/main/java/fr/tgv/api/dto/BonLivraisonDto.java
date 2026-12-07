package fr.tgv.api.dto;

import java.time.DateTime;

public record BonLivraisonDto(
        Long idBon
        Long idColis,
        DateTime dateHeureLivraison,
        DateTime dateReception,
        String commentaire,
        String adresseLivree
) {
}
