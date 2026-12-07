package fr.tgv.api.service;

import fr.tgv.api.dto.CommandeDto;
import fr.tgv.api.model.Commande;
import fr.tgv.api.repository.ClientRepository;
import fr.tgv.api.repository.CommandeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ClientRepository clientRepository;

    public CommandeService(CommandeRepository commandeRepository,
                           ClientRepository clientRepository) {
        this.commandeRepository = commandeRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Commande> getAllCommandes() {
        return commandeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Commande getCommandeById(Long id) {
        return commandeRepository.findById(id).orElse(null);
    }

    @Transactional
    public Commande createCommande(CommandeDto dto) {

        if (dto == null || dto.idClient() == null) {
            throw new IllegalArgumentException("La commande est invalide");
        }

        Commande commande = new Commande();
        appliquer(commande, dto);
        return commandeRepository.save(commande);
    }

    /**
     * @return la commande modifiée, ou null si elle n'existe pas
     */
    @Transactional
    public Commande updateCommande(Long id, CommandeDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException("La commande est invalide");
        }

        Commande commande = commandeRepository.findById(id).orElse(null);
        if (commande == null) {
            return null;
        }

        appliquer(commande, dto);
        return commande;
    }

    @Transactional
    public boolean deleteCommande(Long id) {

        if (!commandeRepository.existsById(id)) {
            return false;
        }

        commandeRepository.deleteById(id);
        return true;
    }

    private void appliquer(Commande commande, CommandeDto dto) {

        if (dto.idClient() != null) {
            commande.setClient(clientRepository.findById(dto.idClient())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Client introuvable")));
        }

        if (dto.dateCommande() != null) {
            commande.setDateCommande(dto.dateCommande());
        }

        if (dto.datePrevue() != null) {
            commande.setDatePrevue(dto.datePrevue());
        }

        if (dto.etat() != null) commande.setEtat(dto.etat());
    }
}
