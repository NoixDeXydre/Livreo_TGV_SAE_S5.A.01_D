package fr.tgv.api.repository;

import fr.tgv.api.model.Colis;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.ArrayList;

public interface ColisRepository extends MongoRepository<Colis, String> {

    /**
     * Recherche du colis selon la commande
     */
    ArrayList<Colis> findAllByIdCommande(String idCommande);
}