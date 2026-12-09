<?php
/* =========================================================
   Ressources : ateliers, camions et équipe, lus dans l'API
   Chaque fonction ne fait que les appels dont son onglet a besoin.
   ========================================================= */
require_once __DIR__ . '/api.php';

// Ateliers = points de départ (/points-depart), avec l'adresse du lieu associé
function charger_ateliers(): array
{
    $lieux = [];
    foreach (appel_api('GET', '/lieux') ?? [] as $lieu) {
        $lieux[$lieu['id']] = $lieu;
    }

    // L'API ne rattache pas les pièces à un atelier : le total n'est donné qu'à l'atelier par défaut
    $piecesEnCours = count(array_filter(appel_api('GET', '/pieces') ?? [], fn ($p) => $p['etat'] !== 'livree'));

    $ateliers = [];
    foreach (appel_api('GET', '/points-depart') ?? [] as $point) {
        if (!$point['actif']) {
            continue;
        }
        $lieu = $lieux[$point['idLieu']] ?? null;
        $ateliers[] = [
            'nom'             => $point['nom'],
            'adresse'         => $lieu ? trim($lieu['adresse'] . ', ' . $lieu['codePostal'] . ' ' . $lieu['ville'], ', ') : 'Adresse non renseignée',
            'pieces_en_cours' => $point['estDefaut'] ? $piecesEnCours : null,
            'par_defaut'      => $point['estDefaut'],
        ];
    }

    return $ateliers;
}

// Camions (/camions), avec leur dernière boucle terminée et le livreur de cette boucle
function charger_camions(): array
{
    $livreurs = [];
    foreach (appel_api('GET', '/utilisateurs') ?? [] as $u) {
        $livreurs[$u['id']] = $u['identifiant'];
    }

    // Dernière tournée terminée de chaque camion (la plus récente par date)
    $dernieres = [];
    foreach (appel_api('GET', '/tournees') ?? [] as $t) {
        if ($t['etat'] !== 'terminee' || $t['distanceTotaleM'] === null) {
            continue;
        }
        $c = $t['idCamion'];
        if (!isset($dernieres[$c]) || $t['dateTournee'] > $dernieres[$c]['dateTournee']) {
            $dernieres[$c] = $t;
        }
    }

    $camions = [];
    foreach (appel_api('GET', '/camions') ?? [] as $camion) {
        $t = $dernieres[$camion['id']] ?? null;
        $camions[] = [
            'nom'             => 'Camion ' . $camion['immatriculation'],
            'description'     => 'Jusqu’à ' . $camion['nbColisMax'] . ' colis par tournée',
            'immatriculation' => $camion['immatriculation'],
            'derniere_boucle' => $t ? ['date' => $t['dateTournee'], 'km' => (int) round($t['distanceTotaleM'] / 1000)] : null,
            'chauffeur'       => $t ? ($livreurs[$t['idLivreur']] ?? null) : null,
        ];
    }

    return $camions;
}

// Équipe = utilisateurs actifs (/utilisateurs) ; l'outil se déduit du rôle
function charger_equipe(): array
{
    $roles = [
        'operateur' => ['Opérateur de l’atelier', 'Interface Atelier (web)'],
        'livreur'   => ['Livreur', 'Application mobile « T.G.V Livraison »'],
    ];

    $equipe = [];
    foreach (appel_api('GET', '/utilisateurs') ?? [] as $u) {
        if (!$u['actif']) {
            continue;
        }
        [$role, $outil] = $roles[$u['role']] ?? [$u['role'], ''];
        $equipe[] = ['identifiant' => $u['identifiant'], 'role' => $role, 'outil' => $outil];
    }

    return $equipe;
}
