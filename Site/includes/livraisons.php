<?php
/* =========================================================
   Livraisons : bons de livraison lus dans l'API
   Un bon par colis. Il est complété avec /pieces (contenu du colis),
   /articles (poids), /commandes et /clients (nom du client).
   ========================================================= */
require_once __DIR__ . '/api.php';

// Renvoie les bons regroupés par date de tournée (la plus récente d'abord), chacun trié par heure
function charger_tournees(): array
{
    $poids = [];
    foreach (appel_api('GET', '/articles') ?? [] as $a) {
        $poids[$a['idReference']] = $a['poidsUnitaireG'];
    }
    $clients = [];
    foreach (appel_api('GET', '/clients') ?? [] as $c) {
        $clients[$c['id']] = $c['nom'];
    }
    $clientDeLaCommande = [];
    foreach (appel_api('GET', '/commandes') ?? [] as $c) {
        $clientDeLaCommande[$c['id']] = $clients[$c['idClient']] ?? 'Client inconnu';
    }

    // Contenu de chaque colis, reconstitué depuis les pièces
    $colis = [];
    foreach (appel_api('GET', '/pieces') ?? [] as $p) {
        if (!$p['idColis']) {
            continue;
        }
        $c = &$colis[$p['idColis']];
        $c['pieces'][] = 'P-' . $p['id'];
        $c['masseG']   = ($c['masseG'] ?? 0) + ($poids[$p['referenceArticle']] ?? 0);
        $c['client']   = $clientDeLaCommande[$p['idCommande']] ?? 'Client inconnu';
        unset($c);
    }

    $tournees = [];
    foreach (appel_api('GET', '/bons-livraison') ?? [] as $bon) {
        $c = $colis[$bon['idColis']] ?? ['pieces' => [], 'masseG' => 0, 'client' => 'Client inconnu'];
        $date = substr($bon['dateHeureLivraison'], 0, 10);

        $tournees[$date][] = [
            'numero'   => 'BL-' . str_pad((string) $bon['id'], 4, '0', STR_PAD_LEFT),
            'client'   => $c['client'],
            'adresse'  => $bon['adresseLivree'],
            'heure'    => substr($bon['dateHeureLivraison'], 11, 5),
            // Un bon sans date de réception est resté sur la tablette du chauffeur (pas de réseau)
            'statut'   => $bon['dateReception'] === null ? 'en_attente' : 'recu',
            'colis'    => [['numero' => 'C-' . $bon['idColis'], 'pieces' => $c['pieces'], 'masse' => $c['masseG'] / 1000]],
            'reserves' => trim((string) $bon['commentaire']) !== '' ? [trim($bon['commentaire'])] : [],
        ];
    }

    krsort($tournees);
    foreach ($tournees as &$bons) {
        usort($bons, fn ($a, $b) => $a['heure'] <=> $b['heure']);
    }
    unset($bons);

    return $tournees;
}
