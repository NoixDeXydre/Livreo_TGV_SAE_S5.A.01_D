package fr.tgv.api.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;

import java.util.HashMap;
import java.util.List;

@Entity
public class Colis {
    public enum Etat {
        EN_ATTENTE,
        EN_PRODUCTION,
        PRODUIT,
        LIVRE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;

    private String commandeId;
    private String clientId;
    private HashMap<String, Etat> piecesIds;

    public Colis() {
    }

    public Colis(String id, String commandeId, String clientId, HashMap<String, Etat> piecesIds) {
        this.id = id;
        this.commandeId = commandeId;
        this.clientId = clientId;
        this.piecesIds = piecesIds;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCommandeId() {
        return commandeId;
    }

    public void setCommandeId(String commandeId) {
        this.commandeId = commandeId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public HashMap<String, Etat> getPiecesIds() {
        return piecesIds;
    }

    public void setPiecesIds(HashMap<String, Etat> piecesIds) {
        this.piecesIds = piecesIds;
    }
}