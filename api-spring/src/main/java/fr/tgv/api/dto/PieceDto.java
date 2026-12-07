package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record PieceDto(
        long idPiece,
        String numero,
        long idCommande,
        String referenceArticle,
        String etat,
        long idColis,
        LocalDateTime dateFabrication
) {
}
