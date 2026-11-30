package fr.tgv.api.repository;

import fr.tgv.api.model.Piece;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PieceRepository extends JpaRepository<Piece, String> {
}