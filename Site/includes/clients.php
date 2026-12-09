<?php
/* =========================================================
   Clients : lecture dans l'API et mise en forme pour les pages
   La forme exacte du JSON (id ou idClient, lieu imbriqué ou
   idLieu) n'est pas encore figée côté API : tout est lu ici,
   à un seul endroit.
   ========================================================= */
require_once __DIR__ . '/api.php';

// Renvoie [id => client] ; les clés sont celles qu'utilisent les pages
function charger_clients(): array
{
    $lieux = [];
    foreach (appel_api('GET', '/lieux') ?? [] as $lieu) {
        $lieux[$lieu['id']] = $lieu;
    }

    $clients = [];
    foreach (appel_api('GET', '/clients') ?? [] as $c) {
        $clients[$c['id'] ?? $c['idClient']] = client_vers_page($c, $lieux);
    }

    return $clients;
}

// null si le client n'existe pas (404) ; toute autre erreur remonte
function charger_client(int $id): ?array
{
    try {
        $c = appel_api('GET', '/clients/' . $id);
    } catch (RuntimeException $e) {
        if ($e->getCode() === 404) {
            return null;
        }
        throw $e;
    }

    $lieu = $c['lieu'] ?? appel_api('GET', '/lieux/' . $c['idLieu']);

    return client_vers_page($c, [$lieu['id'] => $lieu]);
}

function client_vers_page(array $c, array $lieux): array
{
    $lieu = $c['lieu'] ?? $lieux[$c['idLieu']] ?? [];

    return [
        'nom'               => $c['nom'],
        'contact'           => $c['prenom'] ?? '',
        'telephone'         => $c['telephone'] ?? '',
        'email'             => $c['email'] ?? '',
        'adresse'           => $lieu['adresse'] ?? '',
        'code_postal'       => $lieu['codePostal'] ?? '',
        'ville'             => $lieu['ville'] ?? '',
        'adresse_verifiee'  => isset($lieu['latitude'], $lieu['longitude']),
        // Les commandes viendront du service commandes, pas encore disponible
        'commandes'         => [],
        'commandes_a_livrer' => [],
    ];
}
