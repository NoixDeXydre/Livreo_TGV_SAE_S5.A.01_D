package fr.tgv.api.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "pieces")
public class Piece {

    @Id
    private String id;

    private double poids;

    public Piece() {
    }

    public Piece(String id, String poidsString, String etat) {
        double poids;

        try {
            poids = Double.parseDouble(poidsString);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La valeur du poids est incorrect");
        }

        if(poids <= 0.0) {
            throw new IllegalArgumentException("Le poids de la pièce doit être supérieur à 0");
        }

        setId(id);
        setPoids(poids);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public double getPoids() {
        return poids;
    }

    public void setPoids(double poids) {
        this.poids = poids;
    }
}