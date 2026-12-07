package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record BonLivraisonDto(
        Long idBon,
        Long idColis,
        LocalDateTime dateHeureLivraison,
        LocalDateTime dateReception,
        String commentaire,
        String adresseLivree
) {
}
