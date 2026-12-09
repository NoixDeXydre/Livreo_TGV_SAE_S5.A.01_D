<?php
require_once __DIR__ . '/api.php';

function charger_pieces(): array
{
    $articles  = lister_api('/articles', 'idReference');
    $clients   = lister_api('/clients');
    $commandes = lister_api('/commandes');

    $bonDuColis = [];
    foreach (appel_api('GET', '/bons-livraison') ?? [] as $bon) {
        $bonDuColis[$bon['idColis']] = numero_bon($bon['id']);
    }

    $pieces = [];
    foreach (appel_api('GET', '/pieces') ?? [] as $p) {
        $commande = $commandes[$p['idCommande']] ?? null;
        $article  = $articles[$p['referenceArticle']] ?? null;

        // « non livrée » (client absent) : la pièce est revenue à l'atelier, fabriquée et à livrer
        $etat = $p['etat'] === 'non_livree' ? 'fabriquee' : $p['etat'];

        $pieces[] = [
            'id'          => $p['id'],
            'numero'      => 'P-' . $p['id'],
            'designation' => $article['designation'] ?? $p['referenceArticle'],
            'masse'       => ($article['poidsUnitaireG'] ?? 0) / 1000,
            'client'      => $clients[$commande['idClient'] ?? null]['nom'] ?? 'Client inconnu',
            'commande'    => 'CMD-' . $p['idCommande'],
            'date'        => $commande['datePrevue'] ?? substr($p['dateFabrication'] ?? date('Y-m-d'), 0, 10),
            'etat'        => $etat,
            'bon'         => $etat === 'livree' ? ($bonDuColis[$p['idColis']] ?? '') : '',
        ];
    }

    return $pieces;
}
