package fr.tgv.api.controller;

import fr.tgv.api.model.Camion;
import fr.tgv.api.service.CamionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/camions")
public class CamionController {

    private final CamionService camionService;

    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    @GetMapping
    public ResponseEntity<List<Camion>> getAllCamions() {
        return ResponseEntity.ok(camionService.getAllCamions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Camion> getCamionById(@PathVariable Long id) {
        Camion camion = camionService.getCamionById(id);
        return camion != null ? ResponseEntity.ok(camion) : ResponseEntity.notFound().build();
    }
}
