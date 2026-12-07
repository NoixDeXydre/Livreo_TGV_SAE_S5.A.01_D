package fr.tgv.api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(
        name = "etape",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"id_tournee", "ordre"}))
public class Etape {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_etape")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tournee", nullable = false)
    private Tournee tournee;

    /* Position de l'étape dans la boucle, à partir de 1 */
    @Column(name = "ordre", nullable = false)
    private Integer ordre;

    @Column(name = "type", nullable = false, length = 20)
    private String type;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_lieu", nullable = false)
    private Lieu lieu;

    @OneToMany(mappedBy = "etape")
    private List<Colis> colis = new ArrayList<>();
}
