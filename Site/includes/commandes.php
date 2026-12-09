<?php
require_once __DIR__ . '/api.php';
require_once __DIR__ . '/authentification.php';

// Une pièce livrée ou non livrée a forcément été fabriquée
const ETATS_PIECE_FABRIQUEE = ['fabriquee', 'livree', 'non_livree'];

// Commandes à livrer d'abord (date prévue croissante), puis livrées (plus récentes d'abord)
function charger_commandes(): array
{
    $clients = lister_api('/clients');
    $lieux   = lister_api('/lieux');
    $poids   = array_column(appel_api('GET', '/articles') ?? [], 'poidsUnitaireG', 'idReference');

    $piecesParCommande = [];
    $commandeDuColis   = [];
    foreach (appel_api('GET', '/pieces') ?? [] as $p) {
        $piecesParCommande[$p['idCommande']][] = $p;
        if ($p['idColis']) {
            $commandeDuColis[$p['idColis']] = $p['idCommande'];
        }
    }

    // Livraison d'une commande = bon le plus récent de l'un de ses colis
    $livreeLe = [];
    foreach (appel_api('GET', '/bons-livraison') ?? [] as $bon) {
        $idCommande = $commandeDuColis[$bon['idColis']] ?? null;
        $date = substr($bon['dateHeureLivraison'], 0, 10);
        if ($idCommande && $date > ($livreeLe[$idCommande] ?? '')) {
            $livreeLe[$idCommande] = $date;
        }
    }

    // Une seule version : l'atelier par défaut
    $atelier = atelier_par_defaut();

    $commandes = [];
    foreach (appel_api('GET', '/commandes') ?? [] as $c) {
        $pieces     = $piecesParCommande[$c['id']] ?? [];
        $fabriquees = count(array_filter($pieces, fn ($p) => in_array($p['etat'], ETATS_PIECE_FABRIQUEE, true)));
        $enCours    = count(array_filter($pieces, fn ($p) => $p['etat'] === 'en_cours'));
        $masseG     = array_sum(array_map(fn ($p) => $poids[$p['referenceArticle']] ?? 0, $pieces));
        $client     = $clients[$c['idClient']] ?? null;

        // « en_fabrication » côté API couvre aussi une commande dont aucune pièce n'est commencée
        $etat = $c['etat'] === 'en_fabrication' && $fabriquees === 0 && $enCours === 0 ? 'a_faire' : $c['etat'];

        $commandes[] = [
            'id'          => $c['id'],
            'numero'      => 'CMD-' . $c['id'],
            'id_client'   => $c['idClient'],
            'client'      => $client['nom'] ?? 'Client inconnu',
            'adresse'     => $lieux[$client['idLieu'] ?? null]['adresse'] ?? '',
            'pieces'      => count($pieces),
            'masse'       => (int) round($masseG / 1000),
            'date_prevue' => $c['datePrevue'],
            'fabriquees'  => $fabriquees,
            'en_cours'    => $enCours,
            'etat'        => $etat,
            'livree_le'   => $c['etat'] === 'livree' ? ($livreeLe[$c['id']] ?? $c['datePrevue']) : null,
            'atelier'     => $atelier,
        ];
    }

    usort($commandes, function ($a, $b) {
        $aLivree = $a['etat'] === 'livree';
        $bLivree = $b['etat'] === 'livree';
        if ($aLivree !== $bLivree) {
            return $aLivree <=> $bLivree;
        }

        return $aLivree ? [$b['livree_le'], $b['id']] <=> [$a['livree_le'], $a['id']]
                        : [$a['date_prevue'], $a['id']] <=> [$b['date_prevue'], $b['id']];
    });

    return $commandes;
}
