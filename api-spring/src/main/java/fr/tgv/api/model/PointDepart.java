package fr.tgv.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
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

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_lieu", nullable = false)
    private Lieu lieu;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @JsonIgnore
    @OneToMany(mappedBy = "pointDepart")
    private List<Tournee> tournees = new ArrayList<>();

    /* Ids exposés en JSON à la place des associations */
    public Long getIdLieu() {
        return lieu != null ? lieu.getId() : null;
    }
}
