package fr.tgv.api.repository;

import fr.tgv.api.model.Colis;
import fr.tgv.api.model.vue.VueColis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ColisRepository extends JpaRepository<Colis, Long> {

    List<Colis> findAllByTournee_IdOrderByPositionPileAsc(Long idTournee);

    List<VueColis> findAllByCommandId(Long idCommande);
}
