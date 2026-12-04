package fr.tgv.api.repository;

import fr.tgv.api.model.Lieu;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LieuRepository extends JpaRepository<Lieu, Long> {
}
