package fr.tgv.api.service;

import fr.tgv.api.model.Colis;
import fr.tgv.api.model.Tournee;
import fr.tgv.api.repository.ColisRepository;
import fr.tgv.api.repository.PieceRepository;
import fr.tgv.api.repository.TourneeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ChargementService {

    private final TourneeRepository tourneeRepository;
    private final ColisRepository colisRepository;
    private final PieceRepository pieceRepository;

    public ChargementService(
            TourneeRepository tourneeRepository,
            ColisRepository colisRepository,
            PieceRepository pieceRepository) {
        this.tourneeRepository = tourneeRepository;
        this.colisRepository = colisRepository;
        this.pieceRepository = pieceRepository;
    }

    public Tournee optimiserChargement(long tourneeId) {

        Tournee tournee = tourneeRepository.findById(tourneeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tournée introuvable"));

        if (tournee.getColis() == null
                || tournee.getColis().isEmpty()) {
            return tournee;
        }

        List<Colis> colisIds = new ArrayList<>(tournee.getColis());

        colisIds.sort(
                Comparator.comparingDouble(this::calculerPoidsColis)
                        .reversed()
        );

        tournee.setColis(colisIds);

        return tourneeRepository.save(tournee);
    }

    private double calculerPoidsColis(Colis colisId) {
        Colis colis = colisRepository.findById(colisId.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Colis introuvable"));

        return colis.getPoidsG() != null ? colis.getPoidsG() : 0;
    }
}