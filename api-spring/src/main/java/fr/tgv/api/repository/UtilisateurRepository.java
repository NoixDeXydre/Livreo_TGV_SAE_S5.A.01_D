package fr.tgv.api.repository;

import fr.tgv.api.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    /** Retrouve un utilisateur par son identifiant de connexion */
    Optional<Utilisateur> findByIdentifiant(String identifiant);
}
