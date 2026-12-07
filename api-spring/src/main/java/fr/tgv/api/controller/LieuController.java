package fr.tgv.api.controller;

import fr.tgv.api.model.Lieu;
import fr.tgv.api.service.LieuService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lieux")
public class LieuController {

    private final LieuService lieuService;

    public LieuController(LieuService lieuService) {
        this.lieuService = lieuService;
    }

    @GetMapping
    public ResponseEntity<List<Lieu>> getAllLieux() {
        return ResponseEntity.ok(lieuService.getAllLieux());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lieu> getLieuById(@PathVariable Long id) {
        Lieu lieu = lieuService.getLieuById(id);
        return lieu != null ? ResponseEntity.ok(lieu) : ResponseEntity.notFound().build();
    }
}
