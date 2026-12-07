package fr.tgv.api.service;

import fr.tgv.api.model.Colis;
import fr.tgv.api.repository.ColisRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ColisService {

    private final ColisRepository colisRepository;

    public ColisService(ColisRepository colisRepository) {
        this.colisRepository = colisRepository;
    }

    @Transactional(readOnly = true)
    public List<Colis> getAllColisByTournee(Long idTournee) {
        return colisRepository.findAllByTourneeIdOrderByPositionPileAsc(idTournee);
    }

    @Transactional(readOnly = true)
    public Colis getColisById(Long id) {
        return colisRepository.findById(id).orElse(null);
    }

    @Transactional
    public boolean deleteColis(Long id) {
        if (!colisRepository.existsById(id)) {
            return false;
        }

        colisRepository.deleteById(id);
        return true;
    }
}