package fr.tgv.api.service;

import fr.tgv.api.model.PointDepart;
import fr.tgv.api.repository.PointDepartRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PointDepartService {
    public final PointDepartRepository pointDepartRepository;

    public PointDepartService(PointDepartRepository pointDepartRepository) {
        this.pointDepartRepository = pointDepartRepository;
    }

    public List<PointDepart> getAllPointsDepart() {
        return pointDepartRepository.findAll();
    }

    public PointDepart getPointDepartById(Long id) {
        return pointDepartRepository.findById(id).orElse(null);
    }
}
