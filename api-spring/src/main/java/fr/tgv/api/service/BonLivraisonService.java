package fr.tgv.api.service;

import fr.tgv.api.dto.BonLivraisonDto;
import fr.tgv.api.model.BonLivraison;
import fr.tgv.api.repository.BonLivraisonRepository;
import fr.tgv.api.repository.ColisRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BonLivraisonService {

    private final BonLivraisonRepository bonLivraisonRepository;
    private final ColisRepository colisRepository;

    public BonLivraisonService(
            BonLivraisonRepository bonLivraisonRepository,
            ColisRepository colisRepository) {
        this.bonLivraisonRepository = bonLivraisonRepository;
        this.colisRepository = colisRepository;
    }

    @Transactional(readOnly = true)
    public List<BonLivraison> getAllBonsLivraison() {
        return bonLivraisonRepository.findAll();
    }

    @Transactional(readOnly = true)
    public BonLivraison getBonLivraisonById(Long id) {
        return bonLivraisonRepository.findById(id).orElse(null);
    }

    @Transactional
    public BonLivraison createBonLivraison(BonLivraisonDto dto) {
        if (dto == null || dto.idColis() == null) {
            throw new IllegalArgumentException("Le bon est invalide");
        }
        BonLivraison bon = new BonLivraison();
        appliquer(bon, dto);
        return bonLivraisonRepository.save(bon);
    }

    /**
     * @return le bon modifié, ou null s'il n'existe pas
     */
    @Transactional
    public BonLivraison updateBonLivraison(Long id, BonLivraisonDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Le bon est invalide");
        }
        BonLivraison bon = bonLivraisonRepository.findById(id)
                .orElse(null);
        if (bon == null) {
            return null;
        }
        appliquer(bon, dto);
        return bon;
    }

    @Transactional
    public boolean deleteBonLivraison(Long id) {
        if (!bonLivraisonRepository.existsById(id)) {
            return false;
        }
        bonLivraisonRepository.deleteById(id);
        return true;
    }

    private void appliquer(BonLivraison bon, BonLivraisonDto dto) {

        if (dto.idColis() != null) {
            bon.setColis(colisRepository.findById(dto.idColis())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Colis introuvable")));
        }

        if (dto.dateHeureLivraison() != null) {
            bon.setDateHeureLivraison(dto.dateHeureLivraison());
        }

        if (dto.dateReception() != null) {
            bon.setDateReception(dto.dateReception());
        }

        if (dto.commentaire() != null) bon.setCommentaire(dto.commentaire());

        if (dto.adresseLivree() != null) {
            bon.setAdresseLivree(dto.adresseLivree());
        }
    }
}
