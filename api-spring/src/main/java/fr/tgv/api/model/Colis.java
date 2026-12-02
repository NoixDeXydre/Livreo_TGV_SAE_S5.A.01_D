package fr.tgv.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "colis")
public class Colis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_colis")
    private Long id;

    /* Un colis = pièces d'une même commande (donc d'un même client / adresse) */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_commande", nullable = false)
    private Commande commande;

    @Column(name = "poids_g")
    private Integer poidsG;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    /* --- Chargement (à déplacer dans la future table chargement) --- */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tournee")
    private Tournee tournee;

    /* 1 = bas de la pile */
    @Column(name = "position_pile")
    private Integer positionPile;

    // TODO : remplacer par @ManyToOne Etape quand l'entité Etape existera
    @Column(name = "id_etape")
    private Long idEtape;

    @Column(name = "motif_non_livraison", length = 200)
    private String motifNonLivraison;

    // TODO : @OneToMany(mappedBy = "colis") List<Piece> pieces quand Piece aura son @ManyToOne Colis

    public Colis() {
    }

    @PrePersist
    void prePersist() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
    }

    /* Ids exposés en JSON à la place des associations */
    public Long getIdCommande() {
        return commande != null ? commande.getId() : null;
    }

    public Long getIdTournee() {
        return tournee != null ? tournee.getId() : null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Commande getCommande() { return commande; }
    public void setCommande(Commande commande) { this.commande = commande; }

    public Integer getPoidsG() { return poidsG; }
    public void setPoidsG(Integer poidsG) { this.poidsG = poidsG; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public Tournee getTournee() { return tournee; }
    public void setTournee(Tournee tournee) { this.tournee = tournee; }

    public Integer getPositionPile() { return positionPile; }
    public void setPositionPile(Integer positionPile) { this.positionPile = positionPile; }

    public Long getIdEtape() { return idEtape; }
    public void setIdEtape(Long idEtape) { this.idEtape = idEtape; }

    public String getMotifNonLivraison() { return motifNonLivraison; }
    public void setMotifNonLivraison(String motifNonLivraison) { this.motifNonLivraison = motifNonLivraison; }
}
