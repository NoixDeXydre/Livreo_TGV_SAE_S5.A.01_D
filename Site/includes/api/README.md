# Couche d'accès à l'API Livreo (site Atelier)

Le site ne parle jamais à l'API directement depuis une page : il passe par cette couche.

| Fichier | Rôle |
|---|---|
| `config.php` | URL de l'API, délais, proxy (surchargeables par variables d'environnement) |
| `ClientApi.php` | Client HTTP générique (cURL + JSON), instance unique par requête |
| `ApiException.php` | Erreur typée + message affichable pour l'opérateur |
| `ServiceRessource.php` | CRUD générique calqué sur les contrôleurs Spring |
| `ServiceClients.php`, `ServicePieces.php` | Une classe par ressource |
| `../api.php` | Point d'entrée à inclure dans les pages |

## Configuration

| Variable | Défaut | Exemple |
|---|---|---|
| `LIVREO_API_URL` | `http://localhost:8080` | `http://api:8080` dans Docker |
| `LIVREO_API_DELAI_CONNEXION` | `3` (s) | |
| `LIVREO_API_DELAI_REPONSE` | `10` (s) | |
| `LIVREO_API_PROXY` | aucun | `193.54.203.134:8080` à l'IUT |

Prérequis : PHP 8.1 ou plus, extension `curl` activée.

## Utilisation dans une page

```php
require __DIR__ . '/includes/api.php';

$erreur = null;
try {
    $clients = serviceClients()->lister();
} catch (ApiException $e) {
    $clients = [];
    $erreur  = erreur_api($e); // journalise le détail, renvoie la phrase à afficher
}
```

Méthodes de chaque service : `lister()`, `trouver($id)` (null si 404), `creer($donnees)` (renvoie l'id lu dans `Location`), `modifier($id, $donnees)` (PATCH), `supprimer($id)`.

## Erreurs gérées

| Type (`$e->getType()`) | Cas |
|---|---|
| `connexion` | serveur éteint, mauvaise adresse, réseau coupé |
| `delai` | pas de réponse dans le délai |
| `requete_invalide` | 400 / 422 |
| `introuvable` | 404 |
| `conflit` | 409 |
| `serveur` | 5xx |
| `reponse_invalide` | réponse 2xx qui n'est pas du JSON |
| `inattendue` | tout autre code |

## Ajouter une ressource

Créer `ServiceXxx extends ServiceRessource` avec `chemin()` qui renvoie `'xxx'`, l'inclure dans `../api.php` et ajouter sa fonction d'accès.
