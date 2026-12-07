package fr.tgv.api.service;

import fr.tgv.api.dto.CommandeDto;
import fr.tgv.api.model.Commande;
import fr.tgv.api.repository.CommandeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;

    public CommandeService(CommandeRepository commandeRepository) {
        this.commandeRepository = commandeRepository;
    }

    public List<Commande> getAllCommandes() {
        return commandeRepository.findAll();
    }

    public Commande getCommandeById(Long id) {
        return commandeRepository.findById(id).orElse(null);
    }

    public Commande createCommande(Commande commande) {
        if (commande == null) {
            throw new IllegalArgumentException("La commande est invalide");
        }

        return commandeRepository.save(commande);
    }

    public Commande updateCommande(Long id, Commande commande) {
        if (commande == null) {
            throw new IllegalArgumentException("La commande est invalide");
        }

        if (commandeRepository.existsById(id)) {
            return null;
        }

        return commandeRepository.save(commande);
    }

    public boolean deleteCommande(Long id) {
        if (!commandeRepository.existsById(id)) {
            return false;
        }

        commandeRepository.deleteById(id);
        return true;
    }
}