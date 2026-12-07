package fr.tgv.api.repository;

import fr.tgv.api.model.PointDepart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointDepartRepository extends JpaRepository<PointDepart, Long> {
}
