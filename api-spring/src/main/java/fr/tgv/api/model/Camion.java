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
@Table(name = "camion")
public class Camion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_camion")
    private Long id;

    @Column(name = "immatriculation", nullable = false, length = 9,
            columnDefinition = "CHAR(9)")
    private String immatriculation;

    @Column(name = "nb_colis_max")
    private Integer nbColisMax;

    @Column(name = "poids_max_g")
    private Integer poidsMaxG;

    @JsonIgnore
    @OneToMany(mappedBy = "camion")
    private List<Tournee> tournees = new ArrayList<>();
}
