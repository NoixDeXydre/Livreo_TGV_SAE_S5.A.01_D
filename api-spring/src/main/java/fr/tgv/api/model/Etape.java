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
@Table(
        name = "etape",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"id_tournee", "ordre"}))
public class Etape {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_etape")
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tournee", nullable = false)
    private Tournee tournee;

    /* Position de l'étape dans la boucle, à partir de 1 */
    @Column(name = "ordre", nullable = false)
    private Integer ordre;

    @Column(name = "type", nullable = false, length = 20)
    private String type;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_lieu", nullable = false)
    private Lieu lieu;

    @JsonIgnore
    @OneToMany(mappedBy = "etape")
    private List<Colis> colis = new ArrayList<>();

    /* Ids exposés en JSON à la place des associations */
    public Long getIdTournee() {
        return tournee != null ? tournee.getId() : null;
    }

    public Long getIdLieu() {
        return lieu != null ? lieu.getId() : null;
    }
}
