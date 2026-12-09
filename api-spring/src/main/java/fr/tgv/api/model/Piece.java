package fr.tgv.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(name = "piece")
public class Piece {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_piece")
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_commande", nullable = false)
    private Commande commande;

    /* Null tant que la pièce n'est pas emballée */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_colis")
    private Colis colis;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reference_article", nullable = false)
    private Article article;

    @Column(name = "etat", length = 20)
    private String etat;

    @Column(name = "date_fabrication")
    private LocalDateTime dateFabrication;

    /* Ids exposés en JSON à la place des associations */
    public Long getIdCommande() {
        return commande != null ? commande.getId() : null;
    }

    public Long getIdColis() {
        return colis != null ? colis.getId() : null;
    }

    public String getReferenceArticle() {
        return article != null ? article.getIdReference() : null;
    }
}
