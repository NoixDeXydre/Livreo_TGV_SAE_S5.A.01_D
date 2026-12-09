package fr.tgv.api.service;

import fr.tgv.api.model.Colis;
import fr.tgv.api.model.Tournee;
import fr.tgv.api.repository.ColisRepository;
import fr.tgv.api.repository.TourneeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ChargementService {

    private final TourneeRepository tourneeRepository;

    private final ColisRepository colisRepository;

    public ChargementService(TourneeRepository tourneeRepository,
                             ColisRepository colisRepository) {
        this.tourneeRepository = tourneeRepository;
        this.colisRepository = colisRepository;
    }

    /**
     * Range les colis de la tournée du plus lourd (bas de pile,
     * position 1) au plus léger (haut de pile).
     * @return la tournée, ou null si elle n'existe pas
     */
    @Transactional
    public Tournee optimiserChargement(Long idTournee) {

        Tournee tournee = tourneeRepository.findById(idTournee)
                .orElse(null);

        if (tournee == null) {
            return null;
        }

        List<Colis> colis = new ArrayList<>(colisRepository
                .findAllByTournee_IdOrderByPositionPileAsc(idTournee));
        colis.sort(Comparator.comparingInt(ChargementService::poids)
                .reversed());
        for (int i = 0; i < colis.size(); i++) {
            colis.get(i).setPositionPile(i + 1);
        }

        return tournee;
    }

    private static int poids(Colis colis) {
        return colis.getPoidsG() != null ? colis.getPoidsG() : 0;
    }
}
