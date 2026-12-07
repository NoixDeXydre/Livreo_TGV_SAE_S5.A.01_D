package fr.tgv.api.controller;

import java.net.URI;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.http.ResponseEntity;
import fr.tgv.api.service.PieceService;
import fr.tgv.api.model.Piece;
import fr.tgv.api.dto.CommandeDto;
import fr.tgv.api.model.Commande;
import fr.tgv.api.service.CommandeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/commandes")
public class CommandeController {

    private final CommandeService commandeService;
    private final PieceService pieceService;

    public CommandeController(CommandeService commandeService, PieceService pieceService) {
        this.pieceService = pieceService;
        this.commandeService = commandeService;
    }

    @GetMapping
    public ResponseEntity<List<Commande>> getAllCommandes() {
        return ResponseEntity.ok(commandeService.getAllCommandes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Commande> getCommandeById(@PathVariable Long id) {
        Commande commande = commandeService.getCommandeById(id);
        return commande != null ? ResponseEntity.ok(commande) : ResponseEntity.notFound().build();
    }

    @PutMapping("addCommande")
    public ResponseEntity<Commande> createCommande(@RequestBody CommandeDto commandeDto) {
        Commande commande = new Commande(commandeDto);
        try {
            Commande cree = commandeService.createCommande(commande);
            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(cree.getId())
                    .toUri();
            return ResponseEntity.created(location).body(cree);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("updateCommande/{id}")
    public ResponseEntity<Commande> updateCommande(@PathVariable Long id, @RequestBody CommandeDto commandeDto) {
        Commande commande = new Commande(commandeDto);
        try {
            Commande modifie = commandeService.updateCommande(id, commande);
            return modifie != null ? ResponseEntity.ok(modifie) : ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("deleteCommande/{id}")
    public ResponseEntity<Void> deleteCommande(@PathVariable Long id) {
        return commandeService.deleteCommande(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/pieces")
    public ResponseEntity<List<Piece>> getPiecesByCommande(@PathVariable Long id) {
        return ResponseEntity.ok(pieceService.getPiecesByCommande(id));
    }
}
