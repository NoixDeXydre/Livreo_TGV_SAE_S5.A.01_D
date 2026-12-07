package fr.tgv.api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "point_depart")
public class PointDepart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_point_depart")
    private Long id;

    @Column(name = "nom", length = 100)
    private String nom;

    @Column(name = "est_defaut", nullable = false)
    private boolean estDefaut;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_lieu", nullable = false)
    private Lieu lieu;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @OneToMany(mappedBy = "pointDepart")
    private List<Tournee> tournees = new ArrayList<>();
}
