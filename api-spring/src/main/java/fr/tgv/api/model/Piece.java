package fr.tgv.api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "piece")
public class Piece {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_piece")
    private Long id;

    @Column(name = "numero", length = 30)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_commande", nullable = false)
    private Commande commande;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reference_article", nullable = false)
    private Article article;

    @Column(name = "etat", length = 20)
    private String etat;

    @Column(name = "date_fabrication")
    private LocalDateTime dateFabrication;

    /* Null tant que la pièce n'est pas emballée */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_colis")
    private Colis colis;
}
