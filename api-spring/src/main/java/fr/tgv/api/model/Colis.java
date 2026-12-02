package fr.tgv.api.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashMap;
import java.util.List;

@Document(collection = "colis")
public class Colis {
    public enum Etat {
        EN_ATTENTE,
        EN_PRODUCTION,
        PRODUIT,
        LIVRE
    }

    @Id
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