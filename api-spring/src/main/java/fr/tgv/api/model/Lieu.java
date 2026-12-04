package fr.tgv.api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "lieu")
public class Lieu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lieu")
    private Long id;

    @Column(name = "adresse", nullable = false, length = 255)
    private String adresse;

    @Column(name = "code_postal", length = 10)
    private String codePostal;

    @Column(name = "ville", length = 100)
    private String ville;

    @Column(name = "latitude", precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 9, scale = 6)
    private BigDecimal longitude;

    @OneToMany(mappedBy = "lieu")
    private List<Client> clients = new ArrayList<>();

    @OneToMany(mappedBy = "lieu")
    private List<PointDepart> pointsDepart = new ArrayList<>();

    @OneToMany(mappedBy = "lieu")
    private List<Etape> etapes = new ArrayList<>();
}
