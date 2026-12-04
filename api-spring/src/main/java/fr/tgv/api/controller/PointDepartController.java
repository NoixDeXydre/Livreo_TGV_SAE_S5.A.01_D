package fr.tgv.api.controller;

import fr.tgv.api.model.PointDepart;
import fr.tgv.api.service.PointDepartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/points-depart")
public class PointDepartController {

    private final PointDepartService pointDepartService;

    public PointDepartController(PointDepartService pointDepartService) {
        this.pointDepartService = pointDepartService;
    }

    @GetMapping
    public ResponseEntity<List<PointDepart>> getAllPointsDepart() {
        return ResponseEntity.ok(pointDepartService.getAllPointsDepart());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PointDepart> getPointDepartById(@PathVariable Long id) {
        PointDepart pointDepart = pointDepartService.getPointDepartById(id);
        return pointDepart != null ? ResponseEntity.ok(pointDepart) : ResponseEntity.notFound().build();
    }
}
