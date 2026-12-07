package fr.tgv.api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "colis")
public class Colis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_colis")
    private Long id;

    @Column(name = "poids_g")
    private Integer poidsG;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tournee")
    private Tournee tournee;

    /* 1 = bas de la pile, chargé en premier */
    @Column(name = "position_pile")
    private Integer positionPile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_etape")
    private long idEtape;

    @Column(name = "motif_non_livraison", length = 200)
    private String motifNonLivraison;

    @OneToMany(mappedBy = "colis")
    private List<Piece> pieces = new ArrayList<>();

    @OneToMany(mappedBy = "commande")
    private List<Commande> commande = new ArrayList<>();

    @OneToMany(mappedBy = "colis")
    private List<BonLivraison> bonsLivraison = new ArrayList<>();
}
