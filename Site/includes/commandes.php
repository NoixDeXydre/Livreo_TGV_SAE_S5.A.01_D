<?php
/* =========================================================
   Commandes : lues dans l'API et mises en forme pour la liste
   Une commande est rassemblée à partir de plusieurs ressources :
   /commandes, /pieces, /articles (poids), /clients, /lieux
   (adresse), /bons-livraison (date de livraison) et
   /points-depart (atelier).
   ========================================================= */
require_once __DIR__ . '/api.php';
require_once __DIR__ . '/authentification.php';

// Pièces dont la fabrication est terminée (une pièce livrée, ou non livrée, a été fabriquée)
const ETATS_PIECE_FABRIQUEE = ['fabriquee', 'livree', 'non_livree'];

// Renvoie la liste des commandes : à livrer d'abord (date prévue croissante), puis livrées (plus récentes d'abord)
function charger_commandes(): array
{
    $clients = [];
    foreach (appel_api('GET', '/clients') ?? [] as $c) {
        $clients[$c['id']] = $c;
    }
    $lieux = [];
    foreach (appel_api('GET', '/lieux') ?? [] as $l) {
        $lieux[$l['id']] = $l;
    }
    $poids = [];
    foreach (appel_api('GET', '/articles') ?? [] as $a) {
        $poids[$a['idReference']] = $a['poidsUnitaireG'];
    }

    // Pièces regroupées par commande ; colis -> commande, pour retrouver les bons de livraison
    $piecesParCommande = [];
    $commandeDuColis   = [];
    foreach (appel_api('GET', '/pieces') ?? [] as $p) {
        $piecesParCommande[$p['idCommande']][] = $p;
        if ($p['idColis']) {
            $commandeDuColis[$p['idColis']] = $p['idCommande'];
        }
    }

    // Date de livraison d'une commande = bon de livraison le plus récent de l'un de ses colis
    $livreeLe = [];
    foreach (appel_api('GET', '/bons-livraison') ?? [] as $bon) {
        $idCommande = $commandeDuColis[$bon['idColis']] ?? null;
        $date = substr($bon['dateHeureLivraison'], 0, 10);
        if ($idCommande && (!isset($livreeLe[$idCommande]) || $date > $livreeLe[$idCommande])) {
            $livreeLe[$idCommande] = $date;
        }
    }

    // L'API ne rattache pas une commande à un atelier : toutes sont affichées sur l'atelier par défaut
    $atelier = atelier_par_defaut();

    $commandes = [];
    foreach (appel_api('GET', '/commandes') ?? [] as $c) {
        $pieces     = $piecesParCommande[$c['id']] ?? [];
        $fabriquees = count(array_filter($pieces, fn ($p) => in_array($p['etat'], ETATS_PIECE_FABRIQUEE, true)));
        $enCours    = count(array_filter($pieces, fn ($p) => $p['etat'] === 'en_cours'));
        $masseG     = array_sum(array_map(fn ($p) => $poids[$p['referenceArticle']] ?? 0, $pieces));
        $client     = $clients[$c['idClient']] ?? null;
        $lieu       = $client ? ($lieux[$client['idLieu']] ?? null) : null;

        // « en_fabrication » côté API : à faire tant qu'aucune pièce n'est commencée ni terminée
        $etat = $c['etat'] === 'en_fabrication' && $fabriquees === 0 && $enCours === 0 ? 'a_faire' : $c['etat'];

        $commandes[] = [
            'id'          => $c['id'],
            'numero'      => 'CMD-' . $c['id'],
            'client'      => $client['nom'] ?? 'Client inconnu',
            'adresse'     => $lieu['adresse'] ?? '',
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
