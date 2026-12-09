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
@Table(name = "client")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_client")
    private Long id;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "prenom", length = 100)
    private String prenom;

    @Column(name = "telephone", length = 20)
    private String telephone;

    @Column(name = "email", length = 255)
    private String email;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_lieu", nullable = false)
    private Lieu lieu;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @JsonIgnore
    @OneToMany(mappedBy = "client")
    private List<Commande> commandes = new ArrayList<>();

    /* Ids exposés en JSON à la place des associations */
    public Long getIdLieu() {
        return lieu != null ? lieu.getId() : null;
    }
}
