package fr.tgv.api.repository;

import fr.tgv.api.model.Colis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.ArrayList;

public interface ColisRepository extends JpaRepository<Colis, String> {
    /**
     * Recherche des colis associés à une commande
     */
    ArrayList<Colis> findAllByIdCommande(String idCommande);
}