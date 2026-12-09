<?php
require __DIR__ . '/../includes/fonctions.php';

$pageActive = 'commandes';

/* =========================================================
   Données : lues dans l'API
   ========================================================= */
require __DIR__ . '/../includes/commandes.php';

$aujourdhui = new DateTimeImmutable();

$erreurApi = null;
try {
    $commandes = charger_commandes();
} catch (RuntimeException $e) {
    $commandes = [];
    $erreurApi = $e->getMessage();
}

$ateliers = array_values(array_unique(array_column($commandes, 'atelier')));


/* =========================================================
   Préparation de l'affichage
   ========================================================= */
$etatsCommande = [
    'a_faire'        => ['À faire',        'etiquette--a-faire'],
    'en_fabrication' => ['En fabrication', 'etiquette--en-cours'],
    'prete'          => ['Prête',          'etiquette--prete'],
    'en_cours_livraison'   => ['En cours de livraison', 'etiquette--accent'],
    'partiellement_livree' => ['Partiellement livrée',  'etiquette--en-cours'],
    'livree'         => ['Livrée',         'etiquette--livree'],
];

// Filtres passés dans l'URL (?filtre=…&atelier=…) ; une valeur inconnue revient au défaut
$filtres = [
    'toutes'   => ['Toutes',   fn ($c) => true],
    'a-livrer' => ['À livrer', fn ($c) => $c['etat'] !== 'livree'],
    'pretes'   => ['Prêtes',   fn ($c) => $c['etat'] === 'prete'],
    'livrees'  => ['Livrées',  fn ($c) => $c['etat'] === 'livree'],
];
$filtreActif  = array_key_exists($_GET['filtre'] ?? '', $filtres) ? $_GET['filtre'] : 'toutes';
$atelierActif = in_array($_GET['atelier'] ?? '', $ateliers, true) ? $_GET['atelier'] : '';

$commandesAtelier = array_filter($commandes, fn ($c) => $atelierActif === '' || $c['atelier'] === $atelierActif);
$commandesAffichees = array_filter($commandesAtelier, $filtres[$filtreActif][1]);

$urlFiltre = fn (string $filtre) => 'liste-commandes.php?' . http_build_query(array_filter(['filtre' => $filtre, 'atelier' => $atelierActif]));

$totalPieces = array_sum(array_column($commandesAffichees, 'pieces'));
$totalMasse  = array_sum(array_column($commandesAffichees, 'masse'));
?>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
    <!-- Seules les ressources du site sont autorisées (aucun CDN, aucune police externe) -->
    <meta http-equiv="Content-Security-Policy" content="default-src 'self'; img-src 'self' data:; object-src 'none'; base-uri 'self'; form-action 'self'">
    <meta name="referrer" content="no-referrer">
    <title>Commandes · T.G.V Atelier</title>

    <link rel="stylesheet" href="../vendor/bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet" href="../css/commun.css">
    <link rel="stylesheet" href="../css/pages/liste-commandes.css">
    <script src="../vendor/bootstrap/js/bootstrap.bundle.min.js" defer></script>
</head>
<body>
<div class="coque">

    <?php require __DIR__ . '/../includes/barre-laterale.php'; ?>

    <div class="coque__colonne">

        <?php require __DIR__ . '/../includes/barre-haute.php'; ?>

        <main class="contenu">

            <!-- En-tête de page -->
            <div class="entete-page">
                <div class="entete-page__titres">
                    <h1 class="titre-l">Commandes</h1>
                    <p class="texte-m texte-secondaire">Saisie et suivi des commandes prêtes à être livrées</p>
                </div>
                <div class="entete-page__actions">
                    <a class="btn btn-primary btn-moyen" href="commande.php"><?= icone('plus', 20) ?>Nouvelle commande</a>
                </div>
            </div>

            <?php if ($erreurApi): ?>
                <div class="bandeau bandeau--avertissement" role="alert">
                    <?= icone('alerte', 20) ?>
                    <span class="bandeau__texte"><?= e($erreurApi) ?></span>
                </div>
            <?php endif; ?>

            <!-- Filtres -->
            <div class="barre-filtres">
                <nav class="filtres" aria-label="Filtrer les commandes">
                    <?php foreach ($filtres as $cle => [$libelle, $test]): ?>
                        <a class="filtre" href="<?= e($urlFiltre($cle)) ?>"<?= $cle === $filtreActif ? ' aria-current="true"' : '' ?>>
                            <?= e($libelle) ?>
                            <span class="filtre__nombre"><?= count(array_filter($commandesAtelier, $test)) ?></span>
                        </a>
                    <?php endforeach; ?>
                </nav>

                <form class="liste-deroulante" action="liste-commandes.php" method="get">
                    <input type="hidden" name="filtre" value="<?= e($filtreActif) ?>">
                    <select class="liste-deroulante__choix" name="atelier" aria-label="Filtrer par atelier">
                        <option value="">Tous les ateliers</option>
                        <?php foreach ($ateliers as $atelier): ?>
                            <option value="<?= e($atelier) ?>"<?= $atelier === $atelierActif ? ' selected' : '' ?>><?= e($atelier) ?></option>
                        <?php endforeach; ?>
                    </select>
                    <span class="liste-deroulante__icone"><?= icone('chevron-bas') ?></span>
                </form>
            </div>

            <!-- Liste des commandes -->
            <section class="panneau-tableau" aria-label="Liste des commandes">
                <div class="table-responsive">
                    <table class="tableau tableau--commandes">
                        <thead>
                            <tr>
                                <th scope="col">Commande</th>
                                <th scope="col">Client</th>
                                <th scope="col">Pièces · masse</th>
                                <th scope="col">Date prévue</th>
                                <th scope="col">Avancement</th>
                                <th scope="col">État</th>
                                <th scope="col">Atelier</th>
                                <th scope="col"><span class="visually-hidden">Actions</span></th>
                            </tr>
                        </thead>
                        <tbody>
                            <?php foreach ($commandesAffichees as $commande):
                                [$etatLibelle, $etatClasse] = $etatsCommande[$commande['etat']];
                                $livree = $commande['etat'] === 'livree'; ?>
                                <tr>
                                    <td><a class="tableau__principal" href="commande.php?id=<?= e($commande['id']) ?>"><?= e($commande['numero']) ?></a></td>
                                    <td>
                                        <span class="tableau__principal tableau__principal--fort"><?= e($commande['client']) ?></span>
                                        <span class="tableau__detail"><?= e($commande['adresse']) ?></span>
                                    </td>
                                    <td>
                                        <span class="tableau__principal"><?= e(pluriel($commande['pieces'], 'pièce', 'pièces')) ?></span>
                                        <span class="tableau__detail"><?= e(nombre($commande['masse'])) ?> kg</span>
                                    </td>
                                    <td><span class="tableau__principal"><?= e(date_courte(new DateTimeImmutable($commande['date_prevue']))) ?></span></td>
                                    <td>
                                        <span class="tableau__detail">
                                            <?php if ($livree): ?>
                                                Livrée le <?= e(date_courte(new DateTimeImmutable($commande['livree_le']), false)) ?>
                                            <?php else: ?>
                                                <?= e($commande['fabriquees']) ?> / <?= e($commande['pieces']) ?> <?= $commande['fabriquees'] > 1 ? 'fabriquées' : 'fabriquée' ?>
                                            <?php endif; ?>
                                        </span>
                                        <progress class="progression<?= $livree ? ' progression--succes' : '' ?>" value="<?= e($commande['fabriquees']) ?>" max="<?= e($commande['pieces']) ?>"
                                                  aria-label="Avancement de la commande <?= e($commande['numero']) ?>"><?= pourcentage($commande['fabriquees'], $commande['pieces']) ?> %</progress>
                                    </td>
                                    <td><span class="etiquette <?= $etatClasse ?>"><?= e($etatLibelle) ?></span></td>
                                    <td><span class="tableau__detail"><?= e($commande['atelier']) ?></span></td>
                                    <td>
                                        <div class="tableau__actions">
                                            <a class="bouton-icone" href="commande.php?id=<?= e($commande['id']) ?>" aria-label="Modifier <?= e($commande['numero']) ?>" title="Modifier"><?= icone('modifier', 22) ?></a>
                                            <button class="bouton-icone" type="button" aria-label="Supprimer <?= e($commande['numero']) ?>" title="Supprimer"><?= icone('supprimer', 22) ?></button>
                                        </div>
                                    </td>
                                </tr>
                            <?php endforeach; ?>

                            <?php if (!$commandesAffichees): ?>
                                <tr>
                                    <td class="tableau__vide" colspan="8">Aucune commande ne correspond à ce filtre.</td>
                                </tr>
                            <?php endif; ?>
                        </tbody>
                    </table>
                </div>

                <p class="panneau-tableau__pied">
                    <?= e(pluriel(count($commandesAffichees), 'commande', 'commandes')) ?>
                    · <?= e(pluriel($totalPieces, 'pièce', 'pièces')) ?>
                    · <?= e(nombre($totalMasse)) ?> kg
                </p>
            </section>

        </main>
    </div>
</div>
</body>
</html>
