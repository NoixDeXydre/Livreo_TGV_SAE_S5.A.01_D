package fr.tgv.api.service;

import fr.tgv.api.model.Camion;
import fr.tgv.api.repository.CamionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CamionService {

    public final CamionRepository camionRepository;

    public CamionService(CamionRepository camionRepository) {
        this.camionRepository = camionRepository;
    }

    public List<Camion> getAllCamions() {
        return camionRepository.findAll();
    }

    public Camion getCamionById(Long id) {
        return camionRepository.findById(id).orElse(null);
    }
}
