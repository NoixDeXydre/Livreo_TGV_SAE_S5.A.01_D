package fr.tgv.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(name = "tournee")
public class Tournee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tournee")
    private Long id;

    @Column(name = "date_tournee", nullable = false)
    private LocalDate dateTournee;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_camion", nullable = false)
    private Camion camion;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_livreur")
    private Utilisateur livreur;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_point_depart", nullable = false)
    private PointDepart pointDepart;

    @Column(name = "etat", length = 20)
    private String etat;

    @Column(name = "algorithme", length = 20)
    private String algorithme;

    @Column(name = "distance_totale_m")
    private Integer distanceTotaleM;

    /* Les étapes n'existent pas sans leur tournée */
    @JsonIgnore
    @OneToMany(mappedBy = "tournee", cascade = CascadeType.ALL,
            orphanRemoval = true)
    @OrderBy("ordre ASC")
    private List<Etape> etapes = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "tournee")
    @OrderBy("positionPile ASC")
    private List<Colis> colis = new ArrayList<>();

    /* Ids exposés en JSON à la place des associations */
    public Long getIdCamion() {
        return camion != null ? camion.getId() : null;
    }

    public Long getIdLivreur() {
        return livreur != null ? livreur.getId() : null;
    }

    public Long getIdPointDepart() {
        return pointDepart != null ? pointDepart.getId() : null;
    }
}
