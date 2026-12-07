package fr.tgv.api.service;

import fr.tgv.api.model.Etape;
import fr.tgv.api.repository.EtapeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EtapeService {
    public final EtapeRepository etapeRepository;

    public EtapeService(EtapeRepository etapeRepository) {
        this.etapeRepository = etapeRepository;
    }

    public List<Etape> getEtapesByTournee(Long id) {
        return etapeRepository.findAllByTourneeIdOrderByOrdreAsc(id);
    }
}
