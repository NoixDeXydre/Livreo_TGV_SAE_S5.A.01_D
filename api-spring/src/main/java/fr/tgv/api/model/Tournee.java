package fr.tgv.api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_camion", nullable = false)
    private Camion camion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_livreur")
    private Utilisateur livreur;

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
    @OneToMany(mappedBy = "tournee", cascade = CascadeType.ALL,
            orphanRemoval = true)
    @OrderBy("ordre ASC")
    private List<Etape> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "tournee")
    @OrderBy("positionPile ASC")
    private List<Colis> colis = new ArrayList<>();
}
