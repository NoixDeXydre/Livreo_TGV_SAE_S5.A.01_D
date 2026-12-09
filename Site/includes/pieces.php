<?php
/* =========================================================
   Pièces : lues dans l'API et mises en forme pour le suivi de fabrication
   Une pièce est rassemblée à partir de /pieces, /articles
   (désignation, poids), /commandes, /clients et /bons-livraison.
   ========================================================= */
require_once __DIR__ . '/api.php';

function charger_pieces(): array
{
    $articles = [];
    foreach (appel_api('GET', '/articles') ?? [] as $a) {
        $articles[$a['idReference']] = $a;
    }
    $clients = [];
    foreach (appel_api('GET', '/clients') ?? [] as $c) {
        $clients[$c['id']] = $c['nom'];
    }
    $commandes = [];
    foreach (appel_api('GET', '/commandes') ?? [] as $c) {
        $commandes[$c['id']] = $c;
    }
    $bonDuColis = [];
    foreach (appel_api('GET', '/bons-livraison') ?? [] as $bon) {
        $bonDuColis[$bon['idColis']] = 'BL-' . str_pad((string) $bon['id'], 4, '0', STR_PAD_LEFT);
    }

    $pieces = [];
    foreach (appel_api('GET', '/pieces') ?? [] as $p) {
        $commande = $commandes[$p['idCommande']] ?? null;
        $article  = $articles[$p['referenceArticle']] ?? null;

        // Une pièce « non livrée » (client absent) est revenue à l'atelier : elle est fabriquée et reste à livrer
        $etat = $p['etat'] === 'non_livree' ? 'fabriquee' : $p['etat'];

        $pieces[] = [
            'id'          => $p['id'],
            'numero'      => 'P-' . $p['id'],
            'designation' => $article['designation'] ?? $p['referenceArticle'],
            'masse'       => ($article['poidsUnitaireG'] ?? 0) / 1000,
            'client'      => $commande ? ($clients[$commande['idClient']] ?? 'Client inconnu') : 'Client inconnu',
            'commande'    => 'CMD-' . $p['idCommande'],
            'date'        => $commande['datePrevue'] ?? substr($p['dateFabrication'] ?? date('Y-m-d'), 0, 10),
            'etat'        => $etat,
            'bon'         => $etat === 'livree' ? ($bonDuColis[$p['idColis']] ?? '') : '',
        ];
    }

    return $pieces;
}
