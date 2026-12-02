package fr.tgv.api.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.util.List;

@Entity
public class Tournee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;

    private LocalDate date;

    private List<String> colisIds;

    private List<String> ordreClientsIds;

    private double distanceKm;

    public Tournee() {
    }

    public Tournee(String id, LocalDate date, List<String> colisIds,
                   List<String> ordreClientsIds, double distanceKm) {
        this.id = id;
        this.date = date;
        this.colisIds = colisIds;
        this.ordreClientsIds = ordreClientsIds;
        this.distanceKm = distanceKm;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<String> getColisIds() {
        return colisIds;
    }

    public void setColisIds(List<String> colisIds) {
        this.colisIds = colisIds;
    }

    public List<String> getOrdreClientsIds() {
        return ordreClientsIds;
    }

    public void setOrdreClientsIds(List<String> ordreClientsIds) {
        this.ordreClientsIds = ordreClientsIds;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }
}