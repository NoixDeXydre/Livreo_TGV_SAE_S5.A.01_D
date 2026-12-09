package fr.tgv.api.controller;

import fr.tgv.api.dto.UtilisateurDTO;
import fr.tgv.api.model.Utilisateur;
import fr.tgv.api.service.UtilisateurService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

/**
 * Controleur REST permettant la gestion des utilisateurs
 */
@RestController
@RequestMapping("/utilisateurs")
public class UtilisateurController {

    /**
     * Service métier permettant la gestion des utilisateurs.
     */
    private final UtilisateurService utilisateurService;

    /**
     * Constructeur du controleur de l'api des utilisateurs
     * @param utilisateurService Service utilisé pour accéder aux données
     *                      des utilisateurs
     */
    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /**
     * Récupère la liste des utilisateurs
     * @return la liste des utilisateurs ou une liste vide s'il n'y en a pas
     */
    @GetMapping
    public ResponseEntity<List<Utilisateur>> getAllUtilisateurs() {
        return ResponseEntity.ok(utilisateurService.getAllUtilisateurs());
    }

    /**
     * Récupère un utilisateur en fonction de son id
     * @param id l'id de l'utilisateur à récupérer
     * @return l'utilisateur et un code
     *              - 200 si l'utilisateur est trouvé
     *              - 400 s'il n'est pas trouvé
     */
    @GetMapping("/{id}")
    public ResponseEntity<Utilisateur> getUtilisateurById(@PathVariable Long id) {
        Utilisateur utilisateur = utilisateurService.getUtilisateurById(id);

        if (utilisateur != null) {
            return ResponseEntity.ok(utilisateur);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Crée un nouveau utilisateur
     * @param utilisateurDTO l'utilisateur à créer
     * @return L'utilisateur créé et un code
     *              - 201 l'utilisateur a bien été créé
     *              - 400 si la requête est erronée
     */
    @PostMapping
    public ResponseEntity<Utilisateur> createUtilisateur(@RequestBody UtilisateurDTO utilisateurDTO) {
        Utilisateur utilisateur = new Utilisateur(utilisateurDTO);
        try {
            Utilisateur utilisateurCree = utilisateurService.createUtilisateur(utilisateur);

            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(utilisateurCree.getId())
                    .toUri();

            return ResponseEntity.created(location).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Modifie un utilisateur
     * @param id l'id de l'utilisateur à modifier
     * @param utilisateurDTO l'utilisateur modifié
     * @return L'utilisateur et un code
     *              - 200 si la modification a été effectuée
     *              - 404 si l'utilisateur à modifier n'as pas été trouvé
     *              - 400 si la requête est erronée
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Utilisateur> updateUtiilsateur(@PathVariable Long id, @RequestBody UtilisateurDTO utilisateurDTO) {
        Utilisateur utilisateur = new Utilisateur(utilisateurDTO);
        try {
            Utilisateur utilisateurModifie = utilisateurService.updateUtilisateur(id, utilisateur);

            if (utilisateurModifie == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(utilisateurModifie);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Supprime un utilisateur
     * @param id l'id de l'utilisateur à modifier
     * @return Un code
     *              - 204 si l'utilisateur a bien été supprimé
     *              - 404 si l'utilisateur n'as pas été trouvé
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Utilisateur> deleteUtilisateur(@PathVariable Long id) {
        if(utilisateurService.deleteUtilisateur(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Vérifie les identifiants d'un utilisateur, envoyés dans l'en-tête
     * « Authorization: Basic base64(identifiant:mot de passe) » plutôt que dans l'URL,
     * pour qu'ils ne se retrouvent ni dans les journaux ni dans l'historique
     * @param autorisation l'en-tête Authorization
     * @return l'utilisateur et un code
     *              - 200 si les identifiants sont bons
     *              - 401 sinon (en-tête absent ou illisible, identifiant inconnu,
     *                mauvais mot de passe ou compte désactivé, sans préciser lequel)
     */
    @GetMapping("/connexion")
    public ResponseEntity<Utilisateur> connexion(
            @RequestHeader(value = "Authorization", required = false) String autorisation) {
        if (autorisation == null || !autorisation.startsWith("Basic ")) {
            return ResponseEntity.status(401).build();
        }

        String identifiant;
        String mdp;
        try {
            String decode = new String(Base64.getDecoder().decode(autorisation.substring(6)), StandardCharsets.UTF_8);
            int separateur = decode.indexOf(':');
            if (separateur < 0) {
                return ResponseEntity.status(401).build();
            }
            identifiant = decode.substring(0, separateur);
            mdp = decode.substring(separateur + 1);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).build();
        }

        Utilisateur utilisateur = utilisateurService.authentifier(identifiant, mdp);

        if (utilisateur == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(utilisateur);
    }
}
