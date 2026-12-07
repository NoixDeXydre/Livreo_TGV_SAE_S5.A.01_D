package fr.tgv.api.model;

import fr.tgv.api.dto.ClientDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "client")
public class Client {

    public Client(ClientDto clientDto) {
        setId(clientDto.idClient());
        setNom(clientDto.nom());
        setPrenom(clientDto.prenom());
        setTelephone(clientDto.telephone());
        setEmail(clientDto.email());
        setLieu(clientDto.idLieu());
        setActif(clientDto.actif());
    }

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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_lieu", nullable = false)
    private long lieu;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @OneToMany(mappedBy = "client")
    private List<Commande> commandes = new ArrayList<>();
}
