package fr.tgv.api.model.vue;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/* Vue SQL en lecture seule : aucune écriture possible via JPA */
@Entity
@Immutable
@Table(name = "vue_colis")
public class VueColis {

    @Id
    @Column(name = "id_colis")
    private Long idColis;

    @Column(name = "id_commande")
    private Long idCommande;

    @Column(name = "id_client")
    private Long idClient;

    @Column(name = "nom_client", length = 100)
    private String nomClient;

    @Column(name = "prenom_client", length = 100)
    private String prenomClient;

    @Column(name = "statut_livraison", length = 11)
    private String statutLivraison;
}
