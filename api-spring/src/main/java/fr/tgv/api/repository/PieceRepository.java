package fr.tgv.api.repository;

import fr.tgv.api.model.Piece;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PieceRepository extends JpaRepository<Piece, Long> {

    List<Piece> findAllByColis_Id(Long idColis);

    List<Piece> findAllByCommande_Id(Long idCommande);
}
