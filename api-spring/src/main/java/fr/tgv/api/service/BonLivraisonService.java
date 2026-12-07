package fr.tgv.api.service;

import fr.tgv.api.dto.BonLivraisonDto;
import fr.tgv.api.model.BonLivraison;
import fr.tgv.api.repository.BonLivraisonRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BonLivraisonService {

    private final BonLivraisonRepository bonLivraisonRepository;

    public BonLivraisonService(BonLivraisonRepository bonLivraisonRepository) {
        this.bonLivraisonRepository = bonLivraisonRepository;
    }

    public List<BonLivraison> getAllBonsLivraison() {
        return bonLivraisonRepository.findAll();
    }

    public BonLivraison getBonLivraisonById(Long id) {
        return bonLivraisonRepository.findById(id).orElse(null);
    }

    public BonLivraison createBonLivraison(BonLivraison bonLivraison) {
        if (bonLivraison == null) {
            throw new IllegalArgumentException("Le bon de livraison est invalide");
        }

        return bonLivraisonRepository.save(bonLivraison);
    }

    public BonLivraison updateBonLivraison(Long id, BonLivraison bonLivraison) {
        if (bonLivraison == null) {
            throw new IllegalArgumentException("Le bon de livraison est invalide");
        }

        /* On vérifie que le bon de livraison existe */
        if (bonLivraisonRepository.existsById(id)) {
            return null;
        }

        return bonLivraisonRepository.save(bonLivraison);
    }

    public boolean deleteBonLivraison(Long id) {
        if (bonLivraisonRepository.existsById(id)) {
            bonLivraisonRepository.deleteById(id);
            return true;
        }

        return false;
    }
}