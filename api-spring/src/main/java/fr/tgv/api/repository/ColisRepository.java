package fr.tgv.api.repository;

import fr.tgv.api.model.Colis;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColisRepository extends JpaRepository<Colis, String> {
}