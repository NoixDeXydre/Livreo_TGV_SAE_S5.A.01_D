package fr.tgv.api.model;

import fr.tgv.api.dto.CommandeDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "commande")
public class Commande {

    public Commande(CommandeDto commandeDto) {
        setId(commandeDto.idClient());
        setIdClient(commandeDto.idClient());
        setDateCommande(commandeDto.dateCommande());
        setDatePrevue(commandeDto.datePrevue());
        setEtat(commandeDto.etat());
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_commande")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_client", nullable = false)
    private long idClient;

    @Column(name = "date_commande")
    private LocalDate dateCommande;

    @Column(name = "date_prevue")
    private LocalDate datePrevue;

    @Column(name = "etat", length = 30)
    private String etat;

    @OneToMany(mappedBy = "commande")
    private List<Piece> pieces = new ArrayList<>();

}
