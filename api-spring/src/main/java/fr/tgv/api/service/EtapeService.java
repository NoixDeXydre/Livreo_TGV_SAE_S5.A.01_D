package fr.tgv.api.service;

import fr.tgv.api.model.Etape;
import fr.tgv.api.repository.EtapeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EtapeService {

    private final EtapeRepository etapeRepository;

    public EtapeService(EtapeRepository etapeRepository) {
        this.etapeRepository = etapeRepository;
    }

    @Transactional(readOnly = true)
    public List<Etape> getEtapesByTournee(Long idTournee) {
        return etapeRepository.findAllByTournee_IdOrderByOrdreAsc(idTournee);
    }
}
