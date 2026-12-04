package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record PieceDto(
        String numero,
        String referenceArticle,
        Long idCommande,
        Long idColis,
        String etat,
        LocalDateTime dateFabrication
) {
}
