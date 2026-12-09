<?php
require_once __DIR__ . '/api.php';
require_once __DIR__ . '/commandes.php';

// Renvoie [id => client], chaque client avec ses commandes
function charger_clients(): array
{
    $lieux = lister_api('/lieux');
    $commandes = commandes_par_client(charger_commandes());

    $clients = [];
    foreach (appel_api('GET', '/clients') ?? [] as $c) {
        $clients[$c['id']] = client_vers_page($c, $lieux[$c['idLieu']] ?? [], $commandes[$c['id']] ?? []);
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

    $commandes = commandes_par_client(charger_commandes());

    return client_vers_page($c, appel_api('GET', '/lieux/' . $c['idLieu']), $commandes[$id] ?? []);
}

function commandes_par_client(array $commandes): array
{
    $parClient = [];
    foreach ($commandes as $commande) {
        $parClient[$commande['id_client']][] = [
            'id'     => $commande['id'],
            'numero' => $commande['numero'],
            'date'   => $commande['livree_le'] ?? $commande['date_prevue'],
            'pieces' => $commande['pieces'],
            'masse'  => $commande['masse'],
            'etat'   => $commande['etat'],
        ];
    }

    return $parClient;
}

function client_vers_page(array $c, array $lieu, array $commandes): array
{
    $aLivrer = array_filter($commandes, fn ($cmd) => $cmd['etat'] !== 'livree');

    return [
        'nom'                => $c['nom'],
        'contact'            => $c['prenom'] ?? '',
        'telephone'          => $c['telephone'] ?? '',
        'email'              => $c['email'] ?? '',
        'adresse'            => $lieu['adresse'] ?? '',
        'code_postal'        => $lieu['codePostal'] ?? '',
        'ville'              => $lieu['ville'] ?? '',
        'adresse_verifiee'   => isset($lieu['latitude'], $lieu['longitude']),
        'commandes'          => $commandes,
        'commandes_a_livrer' => array_column($aLivrer, 'numero'),
    ];
}
