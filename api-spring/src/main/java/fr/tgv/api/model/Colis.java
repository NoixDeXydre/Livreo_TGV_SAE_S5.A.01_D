package fr.tgv.api.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;

import java.util.List;

@Entity
public class Colis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;

    private String commandeId;
    private String clientId;
    private List<String> piecesIds;

    public Colis() {
    }

    public Colis(String id, String commandeId, String clientId, List<String> piecesIds) {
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

    public List<String> getPiecesIds() {
        return piecesIds;
    }

    public void setPiecesIds(List<String> piecesIds) {
        this.piecesIds = piecesIds;
    }
}