package fr.tgv.api.service;

import fr.tgv.api.dto.ColisDto;
import fr.tgv.api.model.Colis;
import fr.tgv.api.model.Commande;
import fr.tgv.api.model.Tournee;
import fr.tgv.api.model.vue.VueColis;
import fr.tgv.api.repository.ColisRepository;
import fr.tgv.api.repository.CommandeRepository;
import fr.tgv.api.repository.TourneeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ColisService {

    private final ColisRepository colisRepository;
    private final CommandeRepository commandeRepository;
    private final TourneeRepository tourneeRepository;

    public ColisService(ColisRepository colisRepository,
                        CommandeRepository commandeRepository,
                        TourneeRepository tourneeRepository) {
        this.colisRepository = colisRepository;
        this.commandeRepository = commandeRepository;
        this.tourneeRepository = tourneeRepository;
    }

    @Transactional(readOnly = true)
    public List<VueColis> getColisByCommande(Long idCommande) {
        return colisRepository.findAllByCommandId(idCommande);
    }

    @Transactional(readOnly = true)
    public Colis getColisById(Long id) {
        return colisRepository.findById(id).orElse(null);
    }

    @Transactional
    public Colis createColis(ColisDto req) {
        if (req == null || req.idCommande() == 0) {
            throw new IllegalArgumentException("Le colis doit être rattaché à une commande");
        }
        Colis colis = new Colis();
        appliquer(colis, req);
        return colisRepository.save(colis);
    }

    /**
     * @return le colis modifié, ou null s'il n'existe pas
     */
    @Transactional
    public Colis updateColis(Long id, ColisDto req) {
        if (req == null) {
            throw new IllegalArgumentException("Le colis est invalide");
        }
        Colis colis = colisRepository.findById(id).orElse(null);
        if (colis == null) {
            return null;
        }
        appliquer(colis, req);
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

    /* Copie les champs non nuls de la requête dans l'entité */
    private void appliquer(Colis colis, ColisDto req) {
        if (req.idCommande() != 0) {
            Commande commande = commandeRepository.findById(req.idCommande())
                    .orElseThrow(() -> new IllegalArgumentException("Commande introuvable"));
            colis.getCommande().add(commande);
        }
        if (req.idTournee() != 0) {
            Tournee tournee = tourneeRepository.findById(req.idTournee())
                    .orElseThrow(() -> new IllegalArgumentException("Tournée introuvable"));
            colis.setTournee(tournee);
        }
        if (req.poidsG() != 0) colis.setPoidsG(req.poidsG());
        if (req.positionPile() != 0) colis.setPositionPile(req.positionPile());
        if (req.idEtape() != 0) colis.setIdEtape(req.idEtape());
        if (req.motifNonLivraison() != null) colis.setMotifNonLivraison(req.motifNonLivraison());
    }

    public List<Colis> getColisByTournee(Long idTournee) {
        return commandeRepository.findByIdTournee(idTournee);
    }
}
