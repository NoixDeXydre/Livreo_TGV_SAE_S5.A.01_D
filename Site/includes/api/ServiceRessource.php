<?php
/* =========================================================
   Service CRUD générique sur une ressource REST de l'API
   Correspond aux contrôleurs Spring : GET /x, GET /x/{id},
   POST /x, PATCH /x/{id}, DELETE /x/{id}.
   Chaque ressource hérite de cette classe et ne fixe que
   son chemin ; les règles propres s'ajoutent dans la sous-classe.
   ========================================================= */
abstract class ServiceRessource
{
    // Chemin de la ressource, par exemple « clients »
    abstract protected function chemin(): string;

    public function __construct(protected readonly ClientApi $api)
    {
    }

    /** @return array<int, array<string, mixed>> liste vide si aucune donnée */
    public function lister(array $parametres = []): array
    {
        return $this->api->get($this->chemin(), $parametres)->donnees ?? [];
    }

    // null si la ressource n'existe pas (404) ; les autres erreurs remontent
    public function trouver(int $id): ?array
    {
        try {
            return $this->api->get($this->chemin() . '/' . $id)->donnees;
        } catch (ApiException $e) {
            if ($e->getType() === ApiException::INTROUVABLE) {
                return null;
            }
            throw $e;
        }
    }

    // Renvoie l'identifiant attribué par l'API (lu dans l'en-tête « Location »)
    public function creer(array $donnees): ?int
    {
        return $this->api->post($this->chemin(), $donnees)->idCree();
    }

    // Modification partielle : seuls les champs fournis sont envoyés
    public function modifier(int $id, array $donnees): ?array
    {
        return $this->api->patch($this->chemin() . '/' . $id, $donnees)->donnees;
    }

    public function supprimer(int $id): void
    {
        $this->api->delete($this->chemin() . '/' . $id);
    }
}
