package fr.tgv.api.controller;

import org.springframework.http.ResponseEntity;
import fr.tgv.api.model.Tournee;
import fr.tgv.api.service.ChargementService;
import org.springframework.web.bind.annotation.*;

@RestController
public class ChargementController {

    private final ChargementService chargementService;

    public ChargementController(ChargementService chargementService) {
        this.chargementService = chargementService;
    }

    @PostMapping("/tournees/{tourneeId}/optimiser-chargement")
    public ResponseEntity<Tournee> optimiserChargement(@PathVariable Long tourneeId) {
        try {
            Tournee tournee = chargementService.optimiserChargement(tourneeId);
            return tournee != null ? ResponseEntity.ok(tournee) : ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}