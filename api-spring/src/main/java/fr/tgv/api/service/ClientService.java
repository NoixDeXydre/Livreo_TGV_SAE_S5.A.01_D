package fr.tgv.api.service;

import fr.tgv.api.dto.ClientDto;
import fr.tgv.api.model.Client;
import fr.tgv.api.repository.ClientRepository;
import fr.tgv.api.repository.LieuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Fait la passerelle entre la base de donnée et l'appelant de l'API
 * pour les opérations concernant les clients
 */
@Service
public class ClientService {

    /** Répertoire qui permet de communiquer avec la table client */
    private final ClientRepository clientRepository;

    private final LieuRepository lieuRepository;

    public ClientService(ClientRepository clientRepository,
                         LieuRepository lieuRepository) {
        this.clientRepository = clientRepository;
        this.lieuRepository = lieuRepository;
    }

    /**
     * Récupère la liste de tous les clients
     * @return la liste des clients
     */
    @Transactional(readOnly = true)
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    /**
     * Récupère un client en fonction de son id
     * @param id l'id du client
     * @return Le client s'il le trouve, null sinon
     */
    @Transactional(readOnly = true)
    public Client getClientById(Long id) {
        return clientRepository.findById(id).orElse(null);
    }

    /**
     * Crée un nouveau client
     * @param dto Les données du client
     * @return Le client créé
     * @throws IllegalArgumentException si les données sont invalides
     */
    @Transactional
    public Client createClient(ClientDto dto) {

        if (dto == null || dto.idLieu() == null) {
            throw new IllegalArgumentException("Le client est invalide");
        }

        Client client = new Client();
        client.setActif(true);
        appliquer(client, dto);
        return clientRepository.save(client);
    }

    /**
     * Met à jour un client existant
     * @param id l'id du client
     * @param dto Les données du client à modifier
     * @return Le client modifié ou null s'il n'est pas trouvé
     * @throws IllegalArgumentException si les données sont invalides
     */
    @Transactional
    public Client updateClient(Long id, ClientDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException("Le client est invalide");
        }

        Client client = clientRepository.findById(id).orElse(null);
        if (client == null) {
            return null;
        }

        appliquer(client, dto);
        return client;
    }

    /**
     * Supprime un client existant
     * @param id l'id du client à supprimer
     * @return vrai si la suppression a été effectuée, faux sinon
     */
    @Transactional
    public boolean deleteClient(Long id) {

        if (!clientRepository.existsById(id)) {
            return false;
        }

        clientRepository.deleteById(id);
        return true;
    }

    /* Copie les champs non nuls du DTO dans l'entité */
    private void appliquer(Client client, ClientDto dto) {

        if (dto.nom() != null) client.setNom(dto.nom());
        if (dto.prenom() != null) client.setPrenom(dto.prenom());
        if (dto.telephone() != null) client.setTelephone(dto.telephone());
        if (dto.email() != null) client.setEmail(dto.email());
        if (dto.actif() != null) client.setActif(dto.actif());
        if (dto.idLieu() != null) {
            client.setLieu(lieuRepository.findById(dto.idLieu())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Lieu introuvable")));
        }
    }
}
