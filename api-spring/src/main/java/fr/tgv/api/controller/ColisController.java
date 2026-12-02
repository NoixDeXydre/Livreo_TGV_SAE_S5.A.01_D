package fr.tgv.api.controller;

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

    @PostMapping
    public ResponseEntity<List<Colis>> getColisByCommande(@RequestBody String idCommande) {
        return ResponseEntity.ok(colisService.getColisByCommande(idCommande));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Colis> getColisById(@PathVariable String id) {
        Colis colis = colisService.getColisById(id);

        if (colis != null) {
            return ResponseEntity.ok(colis);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/addColis")
    public ResponseEntity<Colis> createColis(@RequestBody Colis colis) {
        try {
            Colis colisCree = colisService.createColis(colis);

            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .buildAndExpand(colisCree.getId())
                    .toUri();

            return ResponseEntity.created(location).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("updateColis/{id}")
    public ResponseEntity<Colis> updateColis(@PathVariable String id, @RequestBody Colis colis) {
        try {
            Colis clientModifie = colisService.updateColis(id, colis);

            if (colis == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(clientModifie);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("deleteColis/{id}")
    public ResponseEntity<Colis> deleteColis(@PathVariable String id) {
        if(colisService.deleteColis(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}