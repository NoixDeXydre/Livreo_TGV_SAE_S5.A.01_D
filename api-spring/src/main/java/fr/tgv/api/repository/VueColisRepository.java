package fr.tgv.api.repository;

import fr.tgv.api.model.vue.VueColis;
import org.springframework.data.repository.Repository;

import java.util.List;

/***
 * Lecture seule parce que c'est une vue. Donc on met pas
 * JpaRepository. On met que Repository
 */
public interface VueColisRepository extends Repository<VueColis, Long> {

    List<VueColis> findAllByIdCommande(Long idCommande);

    List<VueColis> findAllByIdClient(Long idClient);
}
