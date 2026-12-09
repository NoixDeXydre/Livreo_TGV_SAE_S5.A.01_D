package fr.tgv.api.service;

import fr.tgv.api.dto.LieuDto;
import fr.tgv.api.model.Lieu;
import fr.tgv.api.repository.LieuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Fait la passerelle entre la base de donnée et l'appelant de l'API
 * pour les opérations concernant les lieux
 */
@Service
public class LieuService {

    /** Répertoire qui permet de communiquer avec la table lieu */
    private final LieuRepository lieuRepository;

    public LieuService(LieuRepository lieuRepository) {
        this.lieuRepository = lieuRepository;
    }

    @Transactional(readOnly = true)
    public List<Lieu> getAllLieux() {
        return lieuRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Lieu getLieuById(Long id) {
        return lieuRepository.findById(id).orElse(null);
    }

    @Transactional
    public Lieu createLieu(LieuDto dto) {
        if (dto == null || dto.adresse() == null) {
            throw new IllegalArgumentException("Le lieu est invalide");
        }
        Lieu lieu = new Lieu();
        appliquer(lieu, dto);
        return lieuRepository.save(lieu);
    }

    /**
     * @return le lieu modifié, ou null s'il n'existe pas
     */
    @Transactional
    public Lieu updateLieu(Long id, LieuDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException("Le lieu est invalide");
        }

        Lieu lieu = lieuRepository.findById(id).orElse(null);
        if (lieu == null) {
            return null;
        }

        appliquer(lieu, dto);
        return lieu;
    }

    @Transactional
    public boolean deletePiece(Long id) {

        if (!lieuRepository.existsById(id)) {
            return false;
        }

        lieuRepository.deleteById(id);
        return true;
    }

    private void appliquer(Lieu lieu, LieuDto dto) {
        if (dto.adresse() != null) lieu.setAdresse(dto.adresse());
        if (dto.codePostal() != null) lieu.setCodePostal(dto.codePostal());
        if (dto.ville() != null) lieu.setVille(dto.ville());
        if (dto.latitude() != null) lieu.setLatitude(dto.latitude());
        if (dto.longitude() != null) lieu.setLongitude(dto.longitude());
    }
}
