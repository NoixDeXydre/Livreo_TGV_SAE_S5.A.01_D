package fr.tgv.api.service;

import fr.tgv.api.model.Colis;
import fr.tgv.api.repository.ColisRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ColisService {

    private final ColisRepository colisRepository;

    public ColisService(ColisRepository colisRepository) {
        this.colisRepository = colisRepository;
    }

    public List<Colis> getColisByCommande(String idCommande) {
        return colisRepository.findAllByIdCommande(idCommande);
    }

    public Colis getColisById(String id) {
        return colisRepository.findById(id).orElse(null);
    }

    public Colis createColis(Colis colis) {
        if (colis == null) {
            throw new IllegalArgumentException("Le colis est invalide");
        }

        return colisRepository.save(colis);
    }

    public Colis updateColis(String id, Colis colis) {
        if (colis == null) {
            throw new IllegalArgumentException("Le colis est invalide");
        }

        /* On vérifie que le colis existe */
        if (colisRepository.existsById(id)) {
            return null;
        }

        return colisRepository.save(colis);
    }

    public boolean deleteColis(String id) {
        /* On vérifie que le client existe */
        if (colisRepository.existsById(id)) {
            /* Sinon, on renvoie une erreur */
            colisRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }
}