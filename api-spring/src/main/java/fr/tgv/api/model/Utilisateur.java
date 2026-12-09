package fr.tgv.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.tgv.api.dto.UtilisateurDTO;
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
@Table(name = "utilisateur")
public class Utilisateur {

    public Utilisateur(UtilisateurDTO utilisateurDto) {
        setId(utilisateurDto.idUtilisateur());
        setIdentifiant(utilisateurDto.identifiant());
        setMotDePasseHash(utilisateurDto.mdp());
        setRole(utilisateurDto.role());
        setNom(utilisateurDto.nom());
        setPrenom(utilisateurDto.prenom());
        setActif(utilisateurDto.actif());
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_utilisateur")
    private Long id;

    @Column(name = "identifiant", nullable = false, unique = true,
            length = 50)
    private String identifiant;

    @JsonIgnore
    @Column(name = "mot_de_passe_hash", nullable = false, length = 255)
    private String motDePasseHash;

    @Column(name = "role", nullable = false, length = 20)
    private String role;

    @Column(name = "nom", length = 100)
    private String nom;

    @Column(name = "prenom", length = 100)
    private String prenom;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @JsonIgnore
    @OneToMany(mappedBy = "livreur")
    private List<Tournee> tournees = new ArrayList<>();
}
