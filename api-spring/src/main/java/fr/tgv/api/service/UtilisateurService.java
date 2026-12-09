package fr.tgv.api.service;

import fr.tgv.api.model.Utilisateur;
import fr.tgv.api.repository.UtilisateurRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Fait la passerelle entre la base de donnée et l'appelant de l'API
 * pour les opérations concernant les utilisateurs
 */
@Service
public class UtilisateurService {

    /** Calcule et vérifie les empreintes de mots de passe (BCrypt) */
    private final BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder();

    /** Répertoire qui permet de communiquer avec la collection utilisateurs */
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Crée un service
     * @param utilisateurRepository répertoire des utilisateurs
     */
    public UtilisateurService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Récupère la liste de tous les utilisateurs
     * @return la liste des utilisateurs
     */
    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    /**
     * Récupère un utilisateur en fonction de son id
     * @param id l'id de l'utilisateur
     * @return L'utilisateur s'il le trouve, null sinon
     */
    public Utilisateur getUtilisateurById(Long id) {
        return utilisateurRepository.findById(id).orElse(null);
    }

    /**
     * Crée un nouveau utilisateur
     * @param utilisateur Les données de l'utilisateur
     * @return L'utilisateur créé
     * @throws IllegalArgumentException si le utilisateur à créer est null
     */
    public Utilisateur createUtilisateur(Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur est invalide");
        }

        utilisateur.setMotDePasseHash(encodeur.encode(utilisateur.getMotDePasseHash()));

        return utilisateurRepository.save(utilisateur);
    }

    /**
     * Met à jour un utilisateur existant
     * @param id l'id de l'utilisateur
     * @param utilisateur Les données de l'utilisateur à modifier
     * @return L'utilisateur modifié ou null s'il n'est pas trouvé
     * @throws IllegalArgumentException si l'utilisateur modifié est null
     */
    public Utilisateur updateUtilisateur(Long id, Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur est invalide");
        }

        /* On vérifie que l'utilisateur existe */
        if (!utilisateurRepository.existsById(id)) {
            return null;
        }

        return utilisateurRepository.save(utilisateur);
    }

    /**
     * Supprime un utilisateur existant
     * @param id id de l'utilisateur
     * @return vrai si la suppression a été effectuée, faux sinon
     */
    public boolean deleteUtilisateur(Long id) {
        /* On vérifie que l'utilisateur existe */
        if (utilisateurRepository.existsById(id)) {
            /* Sinon, on renvoie une erreur */
            utilisateurRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }

    /**
     * Vérifie les identifiants d'un utilisateur
     * @param identifiant l'identifiant de connexion
     * @param mdp le mot de passe en clair
     * @return l'utilisateur si l'identifiant et le mot de passe sont bons
     *         et que le compte est actif, null sinon
     */
    public Utilisateur authentifier(String identifiant, String mdp) {
        if (identifiant == null || mdp == null) {
            return null;
        }

        return utilisateurRepository.findByIdentifiant(identifiant)
                .filter(Utilisateur::isActif)
                .filter(u -> encodeur.matches(mdp, u.getMotDePasseHash()))
                .orElse(null);
    }
}
