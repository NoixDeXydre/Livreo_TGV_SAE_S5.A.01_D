package fr.tgv.api.service;

import fr.tgv.api.dto.TourneeDto;
import fr.tgv.api.model.Tournee;
import fr.tgv.api.repository.CamionRepository;
import fr.tgv.api.repository.PointDepartRepository;
import fr.tgv.api.repository.TourneeRepository;
import fr.tgv.api.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TourneeService {

    private final TourneeRepository tourneeRepository;
    private final CamionRepository camionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PointDepartRepository pointDepartRepository;

    public TourneeService(TourneeRepository tourneeRepository,
                          CamionRepository camionRepository,
                          UtilisateurRepository utilisateurRepository,
                          PointDepartRepository pointDepartRepository) {
        this.tourneeRepository = tourneeRepository;
        this.camionRepository = camionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.pointDepartRepository = pointDepartRepository;
    }

    @Transactional(readOnly = true)
    public List<Tournee> getAllTournees() {
        return tourneeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Tournee getTourneeById(Long id) {
        return tourneeRepository.findById(id).orElse(null);
    }

    @Transactional
    public Tournee createTournee(TourneeDto dto) {

        if (dto == null || dto.dateTournee() == null
                || dto.idCamion() == null || dto.idPointDepart() == null) {
            throw new IllegalArgumentException("La tournée est invalide");
        }

        Tournee tournee = new Tournee();
        appliquer(tournee, dto);
        return tourneeRepository.save(tournee);
    }

    /**
     * @return la tournée modifiée, ou null si elle n'existe pas
     */
    @Transactional
    public Tournee updateTournee(Long id, TourneeDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException("La tournée est invalide");
        }

        Tournee tournee = tourneeRepository.findById(id).orElse(null);
        if (tournee == null) {
            return null;
        }
        appliquer(tournee, dto);
        return tournee;
    }

    @Transactional
    public boolean deleteTournee(Long id) {

        if (!tourneeRepository.existsById(id)) {
            return false;
        }

        tourneeRepository.deleteById(id);
        return true;
    }

    private void appliquer(Tournee tournee, TourneeDto dto) {

        if (dto.dateTournee() != null) {
            tournee.setDateTournee(dto.dateTournee());
        }

        if (dto.idCamion() != null) {
            tournee.setCamion(camionRepository.findById(dto.idCamion())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Camion introuvable")));
        }

        if (dto.idLivreur() != null) {
            tournee.setLivreur(utilisateurRepository
                    .findById(dto.idLivreur())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Livreur introuvable")));
        }

        if (dto.idPointDepart() != null) {
            tournee.setPointDepart(pointDepartRepository
                    .findById(dto.idPointDepart())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Point de départ introuvable")));
        }

        if (dto.etat() != null) tournee.setEtat(dto.etat());

        if (dto.algorithme() != null) {
            tournee.setAlgorithme(dto.algorithme());
        }

        if (dto.distanceTotaleM() != null) {
            tournee.setDistanceTotaleM(dto.distanceTotaleM());
        }
    }
}
