package fr.tgv.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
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

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tournee")
    private Tournee tournee;

    /* 1 = bas de la pile, chargé en premier */
    @Column(name = "position_pile")
    private Integer positionPile;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_etape")
    private Etape etape;

    @Column(name = "motif_non_livraison", length = 200)
    private String motifNonLivraison;

    @JsonIgnore
    @OneToMany(mappedBy = "colis")
    private List<Piece> pieces = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "colis")
    private List<BonLivraison> bonsLivraison = new ArrayList<>();

    /* Ids exposés en JSON à la place des associations */
    public Long getIdTournee() {
        return tournee != null ? tournee.getId() : null;
    }

    public Long getIdEtape() {
        return etape != null ? etape.getId() : null;
    }
}
