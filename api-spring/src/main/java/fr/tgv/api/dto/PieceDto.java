package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record PieceDto(
        long idPiece,
        long referenceArticle,
        long idCommande,
        long idColis,
        String etat,
        LocalDateTime dateFabrication
) {
}
