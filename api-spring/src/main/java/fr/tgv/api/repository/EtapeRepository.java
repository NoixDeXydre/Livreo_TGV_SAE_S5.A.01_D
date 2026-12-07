package fr.tgv.api.repository;

import fr.tgv.api.model.Etape;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtapeRepository extends JpaRepository<Etape, Long> {

    List<Etape> findAllByTourneeIdOrderByOrdreAsc(Long idTournee);
}
