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
@Table(name = "article")
public class Article {

    @Id
    @Column(name = "id_reference", length = 30)
    private String idReference;

    @Column(name = "designation", length = 100)
    private String designation;

    @Column(name = "poids_unitaire_g")
    private Integer poidsUnitaireG;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @JsonIgnore
    @OneToMany(mappedBy = "article")
    private List<Piece> pieces = new ArrayList<>();
}
