package fr.tgv.api.dto;

import java.time.LocalDateTime;

public record PieceDto(
        Long idPiece,
        String referenceArticle,
        Long idCommande,
        Long idColis,
        String etat,
        LocalDateTime dateFabrication
) {
}
