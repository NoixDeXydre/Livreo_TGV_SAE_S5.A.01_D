package fr.tgv.api.model;

import fr.tgv.api.dto.PieceDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "piece")
public class Piece {

    public Piece(PieceDto pieceDto) {
        this.id = pieceDto.idPiece();
        this.idCommande = pieceDto.idCommande();
        this.idColis = pieceDto.idColis();
        this.idArticle = pieceDto.referenceArticle();
        this.etat = pieceDto.etat();
        this.dateFabrication = pieceDto.dateFabrication();
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_piece")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_commande", nullable = false)
    private Long idCommande;

    /* Null tant que la pièce n'est pas emballée */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_colis")
    private Long idColis;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reference_article", nullable = false)
    private long idArticle;

    @Column(name = "etat", length = 20)
    private String etat;

    @Column(name = "date_fabrication")
    private LocalDateTime dateFabrication;
}
