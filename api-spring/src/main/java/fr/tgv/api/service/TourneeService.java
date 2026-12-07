package fr.tgv.api.service;

import fr.tgv.api.model.Tournee;
import fr.tgv.api.repository.TourneeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TourneeService {

    private final TourneeRepository tourneeRepository;

    public TourneeService(TourneeRepository tourneeRepository) {
        this.tourneeRepository = tourneeRepository;
    }

    public List<Tournee> getAllTournees() {
        return tourneeRepository.findAll();
    }

    public Tournee getTourneeById(Long id) {
        return tourneeRepository.findById(id).orElse(null);
    }

    public Tournee createTournee(Tournee tournee) {
        if (tournee == null) {
            throw new IllegalArgumentException("La tournée est invalide");
        }

        return tourneeRepository.save(tournee);
    }

    public Tournee updateTournee(Long id, Tournee tournee) {
        tournee.setId(id);
        return tourneeRepository.save(tournee);
    }

    public boolean deleteTournee(Long id) {
        if (!tourneeRepository.existsById(id)) {
            return false;
        }

        tourneeRepository.deleteById(id);
        return true;
    }
}