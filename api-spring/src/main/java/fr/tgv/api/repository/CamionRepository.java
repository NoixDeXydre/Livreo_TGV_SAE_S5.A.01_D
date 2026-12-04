package fr.tgv.api.repository;

import fr.tgv.api.model.Camion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CamionRepository extends JpaRepository<Camion, Long> {
}
