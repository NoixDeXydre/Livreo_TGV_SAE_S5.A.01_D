package fr.tgv.api.repository;

import fr.tgv.api.model.Colis;
import fr.tgv.api.model.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    List<Colis> findByIdTournee(Long idTournee);
}