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
@Table(name = "commande")
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_commande")
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_client", nullable = false)
    private Client client;

    @Column(name = "date_commande")
    private LocalDate dateCommande;

    @Column(name = "date_prevue")
    private LocalDate datePrevue;

    @Column(name = "etat", length = 30)
    private String etat;

    @JsonIgnore
    @OneToMany(mappedBy = "commande")
    private List<Piece> pieces = new ArrayList<>();

    /* Ids exposés en JSON à la place des associations */
    public Long getIdClient() {
        return client != null ? client.getId() : null;
    }
}
