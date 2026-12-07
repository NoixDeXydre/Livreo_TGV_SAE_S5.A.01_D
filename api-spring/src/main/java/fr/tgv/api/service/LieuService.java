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

    /**
     * Récupère un lieu en fonction de son id
     * @param id l'id de la pièce
     * @return La pièce s'il le trouve, null sinon
     */
    public Lieu getLieuById(long id) {
        return lieuRepository.findById(id).orElse(null);
    }

    /**
     * Crée un nouveau lieu
     * @param lieu Les données de la pièce
     * @return La pièce créée
     * @throws IllegalArgumentException si la pièce à créer est null
     */
    public Lieu createLieu(Lieu lieu) {
        if (lieu == null) {
            throw new IllegalArgumentException("Le pièce est invalide");
        }

        return lieuRepository.save(lieu);
    }

    /**
     * Met à jour un lieu existant
     * @param id l'id de la pièce
     * @param lieu Les données de la pièce à modifier
     * @return Le lieu modifié ou null s'il n'est pas trouvé
     * @throws IllegalArgumentException si le lieu modifié est null
     */
    public Lieu updateLieu(long id, Lieu lieu) {
        if (lieu == null) {
            throw new IllegalArgumentException("La pièce est invalide");
        }

        /* On vérifie que l'utilisateur existe */
        if (lieuRepository.existsById(id)) {
            return null;
        }

        return lieuRepository.save(lieu);
    }

    /**
     * Supprime un lieu existant
     * @param id
     * @return vrai si la suppression a été effectuée, faux sinon
     */
    public boolean deletePiece(long id) {
        /* On vérifie que la pièce existe */
        if (lieuRepository.existsById(id)) {
            /* Sinon, on renvoie une erreur */
            lieuRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }
}
