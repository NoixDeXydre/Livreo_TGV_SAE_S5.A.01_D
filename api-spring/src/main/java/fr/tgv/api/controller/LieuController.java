package fr.tgv.api.controller;

import fr.tgv.api.dto.LieuDto;
import fr.tgv.api.dto.PieceDto;
import fr.tgv.api.model.Lieu;
import fr.tgv.api.model.Piece;
import fr.tgv.api.service.LieuService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Fait la passerelle entre la base de donnée et l'appelant de l'API
 * pour les opérations concernant les lieux
 */
@RestController
@RequestMapping("/lieux")
public class LieuController {

    /**
     * Service métier permettant la gestion des lieux.
     */
    private final LieuService lieuService;

    /**
     * Constructeur du controleur de l'api des lieux
     * @param lieuService Service utilisé pour accéder aux données
     *                    des lieux
     */
    public LieuController(LieuService lieuService) {
        this.lieuService = lieuService;
    }

    /**
     * Récupère la liste des lieux
     * @return la liste des lieux ou une liste vide s'il n'y en a pas
     */
    @GetMapping
    public ResponseEntity<List<Lieu>> getAllLieux() {
        return ResponseEntity.ok(lieuService.getAllLieux());
    }

    /**
     * Récupère un lieu en fonction de son id
     * @param id l'id du lieu à récupérer
     * @return le lieu et un code
     *              - 200 si le lieu est trouvé
     *              - 400 s'il n'est pas trouvé
     */
    @GetMapping("/{id}")
    public ResponseEntity<Lieu> getLieuById(@PathVariable Long id) {
        Lieu lieu = lieuService.getLieuById(id);
        return lieu != null ? ResponseEntity.ok(lieu) : ResponseEntity.notFound().build();
    }

    /**
     * Crée un nouveau lieu
     * @param lieuDto la pièce à créer
     * @return La pièce créée et un code
     *              - 201 la pièce a bien été créé
     *              - 400 si la requête est erronée
     */
    @PutMapping("addLieu")
    public ResponseEntity<Lieu> createLieu(@RequestBody LieuDto lieuDto) {
        Lieu lieu = new Lieu(lieuDto);
        try {
            Lieu pieceCree = lieuService.createLieu(lieu);

            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(pieceCree.getId())
                    .toUri();

            return ResponseEntity.created(location).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Modifie un lieu
     * @param id l'id du lieu à modifier
     * @param lieuDto le lieu modifié
     * @return Le lieu et un code
     *              - 200 si la modification a été effectuée
     *              - 404 si la pièce à modifier n'as pas été trouvé
     *              - 400 si la requête est erronée
     */
    @PatchMapping("updateLieu/{id}")
    public ResponseEntity<Lieu> updatePiece(@PathVariable Long id, @RequestBody LieuDto lieuDto) {
        Lieu lieu = new Lieu(lieuDto);
        try {
            Lieu lieuModifie = lieuService.updateLieu(id, lieu);

            if (lieuModifie == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(lieuModifie);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Supprime un lieu
     * @param id l'id du lieu à modifier
     * @return Un code
     *              - 204 si le lieu a bien été supprimé
     *              - 404 si le lieu n'as pas été trouvé
     */
    @DeleteMapping("deleteLieu/{id}")
    public ResponseEntity<Lieu> deletePiece(@PathVariable Long id) {
        return lieuService.deletePiece(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
