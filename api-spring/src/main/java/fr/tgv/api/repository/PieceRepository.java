package fr.tgv.api.repository;

import java.util.List;
import fr.tgv.api.model.Piece;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PieceRepository extends JpaRepository<Piece, Long> {
    List<Piece> findAllByColis_Id(Long idColis);
    List<Piece> findAllByCommande_Id(Long idCommande);
}