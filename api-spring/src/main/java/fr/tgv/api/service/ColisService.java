package fr.tgv.api.service;

import fr.tgv.api.dto.ColisDto;
import fr.tgv.api.model.Colis;
import fr.tgv.api.model.vue.VueColis;
import fr.tgv.api.repository.ColisRepository;
import fr.tgv.api.repository.EtapeRepository;
import fr.tgv.api.repository.TourneeRepository;
import fr.tgv.api.repository.VueColisRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ColisService {

    private final ColisRepository colisRepository;
    private final VueColisRepository vueColisRepository;
    private final TourneeRepository tourneeRepository;
    private final EtapeRepository etapeRepository;

    public ColisService(ColisRepository colisRepository,
                        VueColisRepository vueColisRepository,
                        TourneeRepository tourneeRepository,
                        EtapeRepository etapeRepository) {
        this.colisRepository = colisRepository;
        this.vueColisRepository = vueColisRepository;
        this.tourneeRepository = tourneeRepository;
        this.etapeRepository = etapeRepository;
    }

    @Transactional(readOnly = true)
    public List<Colis> getAllColis() {
        return colisRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<VueColis> getColisByCommande(Long idCommande) {
        return vueColisRepository.findAllByIdCommande(idCommande);
    }

    @Transactional(readOnly = true)
    public List<Colis> getColisByTournee(Long idTournee) {
        return colisRepository
                .findAllByTournee_IdOrderByPositionPileAsc(idTournee);
    }

    @Transactional(readOnly = true)
    public Colis getColisById(Long id) {
        return colisRepository.findById(id).orElse(null);
    }

    @Transactional
    public Colis createColis(ColisDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException("Le colis est invalide");
        }

        Colis colis = new Colis();
        colis.setDateCreation(LocalDateTime.now());
        appliquer(colis, dto);

        return colisRepository.save(colis);
    }

    /**
     * @return le colis modifié, ou null s'il n'existe pas
     */
    @Transactional
    public Colis updateColis(Long id, ColisDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException("Le colis est invalide");
        }

        Colis colis = colisRepository.findById(id).orElse(null);
        if (colis == null) {
            return null;
        }

        appliquer(colis, dto);
        return colis;
    }

    @Transactional
    public boolean deleteColis(Long id) {
        if (!colisRepository.existsById(id)) {
            return false;
        }
        colisRepository.deleteById(id);
        return true;
    }

    /* Copie les champs non nuls du DTO dans l'entité */
    private void appliquer(Colis colis, ColisDto dto) {

        if (dto.idTournee() != null) {
            colis.setTournee(tourneeRepository.findById(dto.idTournee())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Tournée introuvable")));
        }

        if (dto.idEtape() != null) {
            colis.setEtape(etapeRepository.findById(dto.idEtape())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Étape introuvable")));
        }

        if (dto.poidsG() != null) colis.setPoidsG(dto.poidsG());
        if (dto.positionPile() != null) {
            colis.setPositionPile(dto.positionPile());
        }

        if (dto.motifNonLivraison() != null) {
            colis.setMotifNonLivraison(dto.motifNonLivraison());
        }
    }
}
