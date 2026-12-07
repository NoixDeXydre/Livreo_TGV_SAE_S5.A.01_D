package fr.tgv.api.controller;

import java.net.URI;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.http.ResponseEntity;
import fr.tgv.api.dto.BonLivraisonDto;
import fr.tgv.api.model.BonLivraison;
import fr.tgv.api.service.BonLivraisonService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bons-livraison")
public class BonLivraisonController {

    private final BonLivraisonService bonLivraisonService;

    public BonLivraisonController(BonLivraisonService bonLivraisonService) {
        this.bonLivraisonService = bonLivraisonService;
    }

    @GetMapping
    public ResponseEntity<List<BonLivraison>> getAllBonsLivraison() {
        return ResponseEntity.ok(bonLivraisonService.getAllBonsLivraison());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BonLivraison> getBonLivraisonById(@PathVariable Long id) {
        BonLivraison bonLivraison = bonLivraisonService.getBonLivraisonById(id);
        return bonLivraison != null ? ResponseEntity.ok(bonLivraison) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<BonLivraison> createBonLivraison(@RequestBody BonLivraisonDto bonLivraisonDto) {
        BonLivraison bonLivraison = new BonLivraison(bonLivraisonDto);
        try {
            BonLivraison cree = bonLivraisonService.createBonLivraison(bonLivraison);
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

    @PutMapping("/{id}")
    public ResponseEntity<BonLivraison> updateBonLivraison(@PathVariable Long id, @RequestBody BonLivraisonDto bonLivraisonDto) {
        BonLivraison bonLivraison = new BonLivraison(bonLivraisonDto);
        try {
            BonLivraison modifie = bonLivraisonService.updateBonLivraison(id, bonLivraison);
            return modifie != null ? ResponseEntity.ok(modifie) : ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBonLivraison(@PathVariable Long id) {
        return bonLivraisonService.deleteBonLivraison(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}