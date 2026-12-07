package fr.tgv.api.service;

import fr.tgv.api.model.Lieu;
import fr.tgv.api.repository.LieuRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Fait la passerelle entre la base de donnée et l'appelant de l'API
 * pour les opérations concernant les lieux
 */
@Service
public class LieuService {

    /** Répertoire qui permet de communiquer avec la collection lieu */
    private final LieuRepository lieuRepository;

    /**
     * Crée un service
     * @param lieuRepository répertoire des lieux
     */
    public LieuService(LieuRepository lieuRepository) {
        this.lieuRepository = lieuRepository;
    }

    /**
     * Récupère la liste de tous les lieux
     * @return la liste des lieux
     */
    public List<Lieu> getAllLieux() {
        return lieuRepository.findAll();
    }

    public Lieu getLieuById(long id) {
        return lieuRepository.findById(id).orElse(null);
    }
}
