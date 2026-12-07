package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record BonLivraisonDto(
        long idBon,
        long idColis,
        LocalDateTime dateHeureLivraison,
        LocalDateTime dateReception,
        String commentaire,
        String adresseLivree
) {
}
