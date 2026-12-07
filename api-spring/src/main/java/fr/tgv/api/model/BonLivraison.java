package fr.tgv.api.model;

import fr.tgv.api.dto.BonLivraisonDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "bon_livraison")
public class BonLivraison {

    public BonLivraison(BonLivraisonDto bonLivraisonDto) {
        setId(bonLivraisonDto.idBon());
        setIdColis(bonLivraisonDto.idColis());
        setDateHeureLivraison(bonLivraisonDto.dateHeureLivraison());
        setDateReception(bonLivraisonDto.dateReception());
        setCommentaire(bonLivraisonDto.commentaire());
        setAdresseLivree(bonLivraisonDto.adresseLivree());
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bon")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_colis", nullable = false)
    private long idColis;

    @Column(name = "date_heure_livraison")
    private LocalDateTime dateHeureLivraison;

    @Column(name = "date_reception")
    private LocalDateTime dateReception;

    @Column(name = "commentaire", length = 200)
    private String commentaire;

    /* Copie de l'adresse au moment de la livraison */
    @Column(name = "adresse_livree", length = 255)
    private String adresseLivree;
}
