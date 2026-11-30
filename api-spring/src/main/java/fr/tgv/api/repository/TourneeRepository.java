package fr.tgv.api.repository;

import fr.tgv.api.model.Tournee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourneeRepository extends JpaRepository<Tournee, String> {
}