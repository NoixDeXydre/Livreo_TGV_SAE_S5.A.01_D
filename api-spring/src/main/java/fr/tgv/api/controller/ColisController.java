package fr.tgv.api.controller;

import fr.tgv.api.model.vue.VueColis;
import fr.tgv.api.dto.ColisDto;
import fr.tgv.api.model.Colis;
import fr.tgv.api.service.ColisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/colis")
public class ColisController {

    private final ColisService colisService;

    public ColisController(ColisService colisService) {
        this.colisService = colisService;
    }

    @GetMapping
    public ResponseEntity<List<Colis>> getAllColis() {
        return ResponseEntity.ok(colisService.getAllColis());
    }

    @GetMapping("/commande/{idCommande}")
    public ResponseEntity<List<VueColis>> getColisByCommande(@PathVariable Long idCommande) {
        return ResponseEntity.ok(colisService.getColisByCommande(idCommande));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Colis> getColisById(@PathVariable Long id) {
        Colis colis = colisService.getColisById(id);
        return colis != null ? ResponseEntity.ok(colis) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Colis> createColis(@RequestBody ColisDto req) {

        try {
            Colis colisCree = colisService.createColis(req);
            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(colisCree.getId())
                    .toUri();
            return ResponseEntity.created(location).body(colisCree);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Colis> updateColis(@PathVariable Long id, @RequestBody ColisDto req) {

        try {
            Colis colisModifie = colisService.updateColis(id, req);
            return colisModifie != null ? ResponseEntity.ok(colisModifie) : ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteColis(@PathVariable Long id) {
        return colisService.deleteColis(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
