package fr.tgv.api.repository;

import fr.tgv.api.model.BonLivraison;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BonLivraisonRepository extends JpaRepository<BonLivraison, String> {
}