<?php
require_once __DIR__ . '/api.php';

// Bons de livraison (un par colis) regroupés par date de tournée, la plus récente d'abord, triés par heure
function charger_tournees(): array
{
    $poids    = array_column(appel_api('GET', '/articles') ?? [], 'poidsUnitaireG', 'idReference');
    $clients  = lister_api('/clients');
    $commandes = lister_api('/commandes');

    $colis = [];
    foreach (appel_api('GET', '/pieces') ?? [] as $p) {
        if (!$p['idColis']) {
            continue;
        }
        $colis[$p['idColis']]['pieces'][] = 'P-' . $p['id'];
        $colis[$p['idColis']]['masseG']   = ($colis[$p['idColis']]['masseG'] ?? 0) + ($poids[$p['referenceArticle']] ?? 0);
        $colis[$p['idColis']]['client']   = $clients[$commandes[$p['idCommande']]['idClient'] ?? null]['nom'] ?? 'Client inconnu';
    }

    $tournees = [];
    foreach (appel_api('GET', '/bons-livraison') ?? [] as $bon) {
        $c = $colis[$bon['idColis']] ?? ['pieces' => [], 'masseG' => 0, 'client' => 'Client inconnu'];
        $date = substr($bon['dateHeureLivraison'], 0, 10);
        $reserve = trim((string) $bon['commentaire']);

        $tournees[$date][] = [
            'numero'   => numero_bon($bon['id']),
            'client'   => $c['client'],
            'adresse'  => $bon['adresseLivree'],
            'heure'    => substr($bon['dateHeureLivraison'], 11, 5),
            // Sans date de réception, le bon n'est pas encore parti de la tablette du chauffeur
            'statut'   => $bon['dateReception'] === null ? 'en_attente' : 'recu',
            'colis'    => [['numero' => 'C-' . $bon['idColis'], 'pieces' => $c['pieces'], 'masse' => $c['masseG'] / 1000]],
            'reserves' => $reserve !== '' ? [$reserve] : [],
        ];
    }

    krsort($tournees);
    foreach ($tournees as &$bons) {
        usort($bons, fn ($a, $b) => $a['heure'] <=> $b['heure']);
    }

    return $tournees;
}
