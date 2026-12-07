package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record PieceDto(
        Long idPiece,
        String numero,
        Long idCommande,
        String referenceArticle,
        String etat,
        Long idColis,
        DateTime dateFabrication
) {
}
