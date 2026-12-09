<?php
/* =========================================================
   Tableau de bord : synthèse lue dans l'API
   Réutilise les chargements des autres pages (commandes,
   livraisons, ressources) et ajoute /tournees et /pieces.
   ========================================================= */
require_once __DIR__ . '/api.php';
require_once __DIR__ . '/commandes.php';
require_once __DIR__ . '/livraisons.php';
require_once __DIR__ . '/ressources.php';

const ETATS_TOURNEE = [
    'preparee'  => 'Préparée, à effectuer',
    'en_cours'  => 'En cours',
    'terminee'  => 'Terminée',
];

function charger_tableau_de_bord(): array
{
    $aujourdhui = new DateTimeImmutable('today');
    $tournees   = appel_api('GET', '/tournees') ?? [];
    usort($tournees, fn ($a, $b) => $a['dateTournee'] <=> $b['dateTournee']);

    // Prochaine tournée : la première non terminée à venir, sinon le prochain jeudi
    $prochaine = ['date' => $aujourdhui->modify('next thursday'), 'etat' => 'À planifier par le chauffeur'];
    foreach ($tournees as $t) {
        if ($t['etat'] !== 'terminee' && $t['dateTournee'] >= $aujourdhui->format('Y-m-d')) {
            $prochaine = ['date' => new DateTimeImmutable($t['dateTournee']), 'etat' => ETATS_TOURNEE[$t['etat']] ?? $t['etat']];
            break;
        }
    }

    // Commandes pas encore parties en livraison, et leurs pièces
    $commandes = array_values(array_filter(
        charger_commandes(),
        fn ($c) => in_array($c['etat'], ['a_faire', 'en_fabrication', 'prete'], true)
    ));
    $repartition = ['tournees' => [], 'a_faire' => 0, 'en_cours' => 0, 'fabriquees' => 0];
    foreach ($commandes as $c) {
        $repartition['fabriquees'] += $c['fabriquees'];
        $repartition['en_cours']   += $c['en_cours'];
        $repartition['a_faire']    += $c['pieces'] - $c['fabriquees'] - $c['en_cours'];
        $repartition['tournees'][$c['date_prevue']] = new DateTimeImmutable($c['date_prevue']);
    }
    ksort($repartition['tournees']);
    $repartition['tournees'] = array_values($repartition['tournees']);

    // Bons de livraison non reçus
    $bonsManquants = [];
    $bonsDeLaDate  = [];
    foreach (charger_tournees() as $date => $bons) {
        foreach ($bons as $bon) {
            $bonsDeLaDate[$date][] = $bon;
            if ($bon['statut'] === 'en_attente') {
                $bonsManquants[] = ['numero' => $bon['numero'], 'client' => $bon['client'], 'tournee' => new DateTimeImmutable($date)];
            }
        }
    }

    // Dernière tournée terminée (l'API ne liste pas les colis d'une tournée : on s'appuie sur les bons du jour)
    $derniere = null;
    foreach (array_reverse($tournees) as $t) {
        if ($t['etat'] === 'terminee') {
            $derniere = $t;
            break;
        }
    }
    $derniereTournee = null;
    if ($derniere) {
        // Colis de la tournée (/colis), client de chaque colis via ses pièces puis sa commande
        $clientDeLaCommande = [];
        foreach (appel_api('GET', '/commandes') ?? [] as $c) {
            $clientDeLaCommande[$c['id']] = $c['idClient'];
        }
        $clientDuColis = [];
        foreach (appel_api('GET', '/pieces') ?? [] as $p) {
            if ($p['idColis']) {
                $clientDuColis[$p['idColis']] = $clientDeLaCommande[$p['idCommande']] ?? null;
            }
        }
        $colisTournee = array_filter(appel_api('GET', '/colis') ?? [], fn ($c) => $c['idTournee'] === $derniere['id']);

        $bonDuColis = [];
        foreach (appel_api('GET', '/bons-livraison') ?? [] as $bon) {
            $bonDuColis[$bon['idColis']] = $bon;
        }
        $colisRemis   = array_filter($colisTournee, fn ($c) => isset($bonDuColis[$c['id']]));
        $bonsDeLaTournee = array_map(fn ($c) => $bonDuColis[$c['id']], $colisRemis);

        $derniereTournee = [
            'id'             => $derniere['id'],
            'date'           => new DateTimeImmutable($derniere['dateTournee']),
            'kilometres'     => (int) round(($derniere['distanceTotaleM'] ?? 0) / 1000),
            // La durée sera calculée par les algorithmes de tournée (pas encore développés)
            'duree'          => 'Non calculée pour l’instant',
            'bons_recus'     => count(array_filter($bonsDeLaTournee, fn ($b) => $b['dateReception'] !== null)),
            'bons'           => count($bonsDeLaTournee),
            'clients_livres' => count(array_unique(array_map(fn ($c) => $clientDuColis[$c['id']] ?? null, $colisRemis))),
            'clients'        => count(array_unique(array_map(fn ($c) => $clientDuColis[$c['id']] ?? null, $colisTournee))),
            'colis_remis'    => count($colisRemis),
            'colis'          => count($colisTournee),
        ];
    }

    $organisation = [
        'ateliers'   => array_column(charger_ateliers(), 'nom'),
        'camions'    => array_column(charger_camions(), 'nom'),
        'chauffeurs' => array_column(array_filter(charger_equipe(), fn ($u) => $u['role'] === 'Livreur'), 'identifiant'),
    ];

    return compact('aujourdhui', 'prochaine', 'commandes', 'bonsManquants', 'derniereTournee', 'repartition', 'organisation');
}
