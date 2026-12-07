package fr.tgv.api.controller;

import java.net.URI;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.http.ResponseEntity;
import fr.tgv.api.service.ColisService;
import fr.tgv.api.service.EtapeService;
import fr.tgv.api.model.Colis;
import fr.tgv.api.model.Etape;
import fr.tgv.api.dto.TourneeDto;
import fr.tgv.api.model.Tournee;
import fr.tgv.api.service.TourneeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tournees")
public class TourneeController {

    private final TourneeService tourneeService;
    private final EtapeService etapeService;
    private final ColisService colisService;

    public TourneeController(TourneeService tourneeService, EtapeService etapeService,
                             ColisService colisService) {
        this.etapeService = etapeService;
        this.colisService = colisService;
        this.tourneeService = tourneeService;
    }

    @GetMapping
    public ResponseEntity<List<Tournee>> getAllTournees() {
        return ResponseEntity.ok(tourneeService.getAllTournees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tournee> getTourneeById(@PathVariable Long id) {
        Tournee tournee = tourneeService.getTourneeById(id);
        return tournee != null ? ResponseEntity.ok(tournee) : ResponseEntity.notFound().build();
    }

    @PutMapping("addTournee")
    public ResponseEntity<Tournee> createTournee(@RequestBody TourneeDto tourneeDto) {
        Tournee tournee = new Tournee(tourneeDto);
        try {
            Tournee cree = tourneeService.createTournee(tournee);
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

    @PatchMapping("updateTournee/{id}")
    public ResponseEntity<Tournee> updateTournee(@PathVariable Long id, @RequestBody TourneeDto tourneeDto) {
        Tournee tournee = new Tournee(tourneeDto);
        try {
            Tournee modifie = tourneeService.updateTournee(id, tournee);
            return modifie != null ? ResponseEntity.ok(modifie) : ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("deleteTournee/{id}")
    public ResponseEntity<Tournee> deleteTournee(@PathVariable Long id) {
        return tourneeService.deleteTournee(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/etapes")
    public ResponseEntity<List<Etape>> getEtapesByTournee(@PathVariable Long id) {
        return ResponseEntity.ok(etapeService.getEtapesByTournee(id));
    }

    @GetMapping("/{id}/colis")
    public ResponseEntity<List<Colis>> getColisByTournee(@PathVariable Long id) {
        return ResponseEntity.ok(colisService.getColisByTournee(id));
    }
}
