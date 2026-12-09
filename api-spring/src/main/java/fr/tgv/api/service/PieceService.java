package fr.tgv.api.service;

import fr.tgv.api.dto.PieceDto;
import fr.tgv.api.model.Colis;
import fr.tgv.api.model.Piece;
import fr.tgv.api.repository.ArticleRepository;
import fr.tgv.api.repository.ColisRepository;
import fr.tgv.api.repository.CommandeRepository;
import fr.tgv.api.repository.PieceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Fait la passerelle entre la base de donnée et l'appelant de l'API
 * pour les opérations concernant les pièces
 */
@Service
public class PieceService {

    private final PieceRepository pieceRepository;
    private final CommandeRepository commandeRepository;
    private final ColisRepository colisRepository;
    private final ArticleRepository articleRepository;

    public PieceService(PieceRepository pieceRepository,
                        CommandeRepository commandeRepository,
                        ColisRepository colisRepository,
                        ArticleRepository articleRepository) {
        this.pieceRepository = pieceRepository;
        this.commandeRepository = commandeRepository;
        this.colisRepository = colisRepository;
        this.articleRepository = articleRepository;
    }

    @Transactional(readOnly = true)
    public List<Piece> getAllPieces() {
        return pieceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Piece getPieceById(Long id) {
        return pieceRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Piece> getPiecesByCommande(Long idCommande) {
        return pieceRepository.findAllByCommande_Id(idCommande);
    }

    @Transactional
    public Piece createPiece(PieceDto dto) {

        if (dto == null || dto.idCommande() == null
                || dto.referenceArticle() == null) {
            throw new IllegalArgumentException("La pièce est invalide");
        }

        Piece piece = new Piece();
        appliquer(piece, dto);
        return pieceRepository.save(piece);
    }

    /**
     * @return la pièce modifiée, ou null si elle n'existe pas
     */
    @Transactional
    public Piece updatePiece(Long id, PieceDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException("La pièce est invalide");
        }

        Piece piece = pieceRepository.findById(id).orElse(null);
        if (piece == null) {
            return null;
        }

        appliquer(piece, dto);
        return piece;
    }

    @Transactional
    public boolean deletePiece(Long id) {

        if (!pieceRepository.existsById(id)) {
            return false;
        }

        pieceRepository.deleteById(id);
        return true;
    }

    private void appliquer(Piece piece, PieceDto dto) {

        if (dto.idCommande() != null) {
            piece.setCommande(commandeRepository.findById(dto.idCommande())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Commande introuvable")));
        }

        if (dto.referenceArticle() != null) {
            piece.setArticle(articleRepository
                    .findById(dto.referenceArticle())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Article introuvable")));
        }

        if (dto.idColis() != null) {
            Colis colis = colisRepository.findById(dto.idColis())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Colis introuvable"));
            verifierMemeCommande(piece, colis);
            piece.setColis(colis);
        }

        if (dto.etat() != null) piece.setEtat(dto.etat());

        if (dto.dateFabrication() != null) {
            piece.setDateFabrication(dto.dateFabrication());
        }
    }

    /*
     * Un colis ne contient que des pièces d'une même commande :
     * la base ne le vérifie pas, on le fait ici.
     */
    private void verifierMemeCommande(Piece piece, Colis colis) {

        boolean autreCommande = colis.getPieces().stream()
                .anyMatch(p -> !p.getIdCommande()
                        .equals(piece.getIdCommande()));
        if (autreCommande) {
            throw new IllegalArgumentException(
                    "Le colis contient les pièces d'une autre commande");
        }
    }
}
