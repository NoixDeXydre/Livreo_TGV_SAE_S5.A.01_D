<?php
require_once __DIR__ . '/api.php';
require_once __DIR__ . '/commandes.php';
require_once __DIR__ . '/livraisons.php';
require_once __DIR__ . '/ressources.php';

const ETATS_TOURNEE = [
    'preparee' => 'Préparée, à effectuer',
    'en_cours' => 'En cours',
    'terminee' => 'Terminée',
];

function charger_tableau_de_bord(): array
{
    $aujourdhui = new DateTimeImmutable('today');
    $tournees   = appel_api('GET', '/tournees') ?? [];
    usort($tournees, fn ($a, $b) => $a['dateTournee'] <=> $b['dateTournee']);

    // Première tournée non terminée à venir, sinon le prochain jeudi
    $prochaine = ['date' => $aujourdhui->modify('next thursday'), 'etat' => 'À planifier par le chauffeur'];
    foreach ($tournees as $t) {
        if ($t['etat'] !== 'terminee' && $t['dateTournee'] >= $aujourdhui->format('Y-m-d')) {
            $prochaine = ['date' => new DateTimeImmutable($t['dateTournee']), 'etat' => ETATS_TOURNEE[$t['etat']] ?? $t['etat']];
            break;
        }
    }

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

    $bonsManquants = [];
    foreach (charger_tournees() as $date => $bons) {
        foreach ($bons as $bon) {
            if ($bon['statut'] === 'en_attente') {
                $bonsManquants[] = ['numero' => $bon['numero'], 'client' => $bon['client'], 'tournee' => new DateTimeImmutable($date)];
            }
        }
    }

    $terminees = array_filter($tournees, fn ($t) => $t['etat'] === 'terminee');

    return [
        'aujourdhui'      => $aujourdhui,
        'prochaine'       => $prochaine,
        'commandes'       => $commandes,
        'bonsManquants'   => $bonsManquants,
        'derniereTournee' => $terminees ? resume_tournee(end($terminees)) : null,
        'repartition'     => $repartition,
        'organisation'    => [
            'ateliers'   => array_column(charger_ateliers(), 'nom'),
            'camions'    => array_column(charger_camions(), 'nom'),
            'chauffeurs' => array_column(array_filter(charger_equipe(), fn ($u) => $u['role'] === 'Livreur'), 'identifiant'),
        ],
    ];
}

// Chiffres d'une tournée : colis prévus (/colis), remis (avec bon de livraison), clients concernés
function resume_tournee(array $tournee): array
{
    $clientDeLaCommande = array_column(appel_api('GET', '/commandes') ?? [], 'idClient', 'id');
    $clientDuColis = [];
    foreach (appel_api('GET', '/pieces') ?? [] as $p) {
        if ($p['idColis']) {
            $clientDuColis[$p['idColis']] = $clientDeLaCommande[$p['idCommande']] ?? null;
        }
    }
    $bonDuColis = array_column(appel_api('GET', '/bons-livraison') ?? [], null, 'idColis');

    $colis = array_filter(appel_api('GET', '/colis') ?? [], fn ($c) => $c['idTournee'] === $tournee['id']);
    $remis = array_filter($colis, fn ($c) => isset($bonDuColis[$c['id']]));
    $clientsDe = fn (array $liste) => count(array_unique(array_map(fn ($c) => $clientDuColis[$c['id']] ?? null, $liste)));

    return [
        'id'             => $tournee['id'],
        'date'           => new DateTimeImmutable($tournee['dateTournee']),
        'kilometres'     => (int) round(($tournee['distanceTotaleM'] ?? 0) / 1000),
        // Sera calculée par les algorithmes de tournée, pas encore développés
        'duree'          => 'Non calculée pour l’instant',
        'clients_livres' => $clientsDe($remis),
        'clients'        => $clientsDe($colis),
        'colis_remis'    => count($remis),
        'colis'          => count($colis),
    ];
}
