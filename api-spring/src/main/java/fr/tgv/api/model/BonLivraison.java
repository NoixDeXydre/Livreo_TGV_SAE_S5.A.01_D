package fr.tgv.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(name = "bon_livraison")
public class BonLivraison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bon")
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_colis", nullable = false)
    private Colis colis;

    @Column(name = "date_heure_livraison")
    private LocalDateTime dateHeureLivraison;

    @Column(name = "date_reception")
    private LocalDateTime dateReception;

    @Column(name = "commentaire", length = 200)
    private String commentaire;

    /* Copie de l'adresse au moment de la livraison */
    @Column(name = "adresse_livree", length = 255)
    private String adresseLivree;

    /* Ids exposés en JSON à la place des associations */
    public Long getIdColis() {
        return colis != null ? colis.getId() : null;
    }
}
