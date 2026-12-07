package fr.tgv.api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "article")
@Getter
@Setter
public class Article {

    @Id
    @Column(name = "id_reference", length = 30)
    private String idReference;

    @Column(name = "designation", length = 100)
    private String designation;

    @Column(name = "poids_unitaire_g")
    private int poidsUnitaireG;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @OneToMany(mappedBy = "article")
    private List<Piece> pieces = new ArrayList<>();
}
