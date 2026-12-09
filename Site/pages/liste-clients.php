<?php
require __DIR__ . '/../includes/fonctions.php';

$pageActive = 'clients';

/* =========================================================
   Données : lues dans l'API
   ========================================================= */
require __DIR__ . '/../includes/clients.php';

$erreurApi = null;
try {
    $clients = charger_clients();
} catch (RuntimeException $e) {
    $clients   = [];
    $erreurApi = $e->getMessage();
}

$aujourdhui = new DateTimeImmutable();


/* =========================================================
   Préparation de l'affichage
   ========================================================= */
$etatsCommande = [
    'a_faire'        => ['À faire',        'etiquette--a-faire'],
    'en_fabrication' => ['En fabrication', 'etiquette--en-cours'],
    'prete'          => ['Prête',          'etiquette--prete'],
    'livree'         => ['Livrée',         'etiquette--livree'],
];

// Client affiché (?id=) : le premier de la liste par défaut
$idActif = isset($clients[(int) ($_GET['id'] ?? 0)]) ? (int) $_GET['id'] : array_key_first($clients);
$client  = $clients[$idActif] ?? null;

$aLivrer    = fn (array $c) => array_filter($c['commandes'], fn ($cmd) => $cmd['etat'] !== 'livree');
$historique = $client ? array_filter($client['commandes'], fn ($cmd) => $cmd['etat'] === 'livree') : [];

$ligneCommande = function (array $commande) use ($etatsCommande): string {
    [$libelle, $classe] = $etatsCommande[$commande['etat']];

    return '<li class="ligne-commande">'
         . '<a class="ligne-commande__numero" href="commande.php?id=' . e($commande['id']) . '">' . e($commande['numero']) . '</a>'
         . '<span class="ligne-commande__details texte-m texte-secondaire">'
         . e(date_courte(new DateTimeImmutable($commande['date']))) . ' · '
         . e(pluriel($commande['pieces'], 'pièce', 'pièces')) . ' · '
         . e(nombre($commande['masse'])) . ' kg</span>'
         . '<span class="etiquette ' . $classe . '">' . e($libelle) . '</span>'
         . '</li>';
};
?>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
    <!-- Seules les ressources du site sont autorisées (aucun CDN, aucune police externe) -->
    <meta http-equiv="Content-Security-Policy" content="default-src 'self'; img-src 'self' data:; object-src 'none'; base-uri 'self'; form-action 'self'">
    <meta name="referrer" content="no-referrer">
    <title>Clients · T.G.V Atelier</title>

    <link rel="stylesheet" href="../vendor/bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet" href="../css/commun.css">
    <link rel="stylesheet" href="../css/pages/liste-clients.css">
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
                    <h1 class="titre-l">Clients</h1>
                    <p class="texte-m texte-secondaire"><?= e(pluriel(count($clients), 'client', 'clients')) ?> · une adresse de livraison chacun</p>
                </div>
                <div class="entete-page__actions">
                    <a class="btn btn-primary btn-moyen" href="client.php"><?= icone('plus', 20) ?>Nouveau client</a>
                </div>
            </div>

            <?php if ($erreurApi): ?>
                <div class="bandeau bandeau--avertissement" role="alert">
                    <?= icone('alerte', 20) ?>
                    <span class="bandeau__texte"><?= e($erreurApi) ?></span>
                </div>
            <?php elseif (!$client): ?>
                <p class="texte-m texte-secondaire">Aucun client pour l’instant.</p>
            <?php else: ?>
            <div class="grille-clients">

                <!-- Liste des clients -->
                <nav class="liste-clients" aria-label="Liste des clients">
                    <?php foreach ($clients as $id => $c): ?>
                        <a class="liste-clients__element" href="liste-clients.php?id=<?= $id ?>"<?= $id === $idActif ? ' aria-current="true"' : '' ?>>
                            <span class="avatar" aria-hidden="true"><?= e(initiales($c['nom'])) ?></span>
                            <span class="liste-clients__texte">
                                <span class="titre-s"><?= e($c['nom']) ?></span>
                                <span class="texte-m texte-secondaire"><?= e($c['adresse']) ?></span>
                            </span>
                            <span class="liste-clients__nombre"><?= count($aLivrer($c)) ?> à livrer</span>
                        </a>
                    <?php endforeach; ?>
                </nav>

                <!-- Fiche du client sélectionné -->
                <section class="fiche-client" aria-labelledby="titre-client">
                    <div class="fiche-client__entete">
                        <div class="fiche-client__identite">
                            <span class="avatar avatar--grand" aria-hidden="true"><?= e(initiales($client['nom'])) ?></span>
                            <div class="d-flex flex-column min-w-0">
                                <h2 class="titre-l" id="titre-client"><?= e($client['nom']) ?></h2>
                                <span class="texte-m texte-secondaire"><?= e($client['adresse']) ?> · <?= e($client['ville']) ?></span>
                            </div>
                        </div>
                        <div class="carte__actions">
                            <a class="btn btn-contour btn-moyen" href="client.php?id=<?= $idActif ?>"><?= icone('modifier', 20) ?>Modifier</a>
                            <a class="btn btn-primary btn-moyen" href="commande.php?client=<?= $idActif ?>"><?= icone('plus', 20) ?>Nouvelle commande</a>
                        </div>
                    </div>

                    <div class="fiche-client__grille">
                        <section class="carte" aria-labelledby="titre-adresse">
                            <h3 class="titre-m" id="titre-adresse">Adresse de livraison</h3>
                            <div class="bloc-adresse">
                                <span class="bloc-adresse__icone"><?= icone('adresse') ?></span>
                                <span class="d-flex flex-column min-w-0">
                                    <span class="titre-s"><?= e($client['adresse']) ?></span>
                                    <span class="texte-m texte-secondaire"><?= e($client['ville']) ?></span>
                                </span>
                            </div>
                            <?php if ($client['adresse_verifiee']): ?>
                                <span class="etiquette etiquette--livree"><?= icone('coche', 16, 2.2) ?>Adresse vérifiée</span>
                            <?php else: ?>
                                <span class="etiquette etiquette--en-cours"><?= icone('alerte', 16, 2.2) ?>Adresse à vérifier</span>
                            <?php endif; ?>
                            <p class="texte-s texte-secondaire">Un client n’a qu’une seule adresse de livraison.</p>
                        </section>

                        <section class="carte" aria-labelledby="titre-contact">
                            <h3 class="titre-m" id="titre-contact">Contact</h3>
                            <div class="contact">
                                <span class="texte-secondaire"><?= icone('personne') ?></span>
                                <span class="d-flex flex-column">
                                    <span><?= e($client['contact']) ?></span>
                                    <span class="texte-s texte-secondaire">Interlocuteur pour les livraisons</span>
                                </span>
                            </div>
                        </section>
                    </div>

                    <section class="carte carte--commandes" aria-labelledby="titre-commandes-client">
                        <h3 class="titre-m" id="titre-commandes-client">Commandes</h3>

                        <h4 class="sous-titre-commandes">À livrer</h4>
                        <?php if ($aLivrer($client)): ?>
                            <ul class="liste-commandes-client">
                                <?php foreach ($aLivrer($client) as $commande): ?>
                                    <?= $ligneCommande($commande) ?>
                                <?php endforeach; ?>
                            </ul>
                        <?php else: ?>
                            <p class="liste-commandes-client__vide texte-m texte-secondaire">Aucune commande en attente de livraison.</p>
                        <?php endif; ?>

                        <h4 class="sous-titre-commandes">Historique</h4>
                        <?php if ($historique): ?>
                            <ul class="liste-commandes-client">
                                <?php foreach ($historique as $commande): ?>
                                    <?= $ligneCommande($commande) ?>
                                <?php endforeach; ?>
                            </ul>
                        <?php else: ?>
                            <p class="liste-commandes-client__vide texte-m texte-secondaire">Aucune commande livrée pour l’instant.</p>
                        <?php endif; ?>
                    </section>
                </section>

            </div>
            <?php endif; ?>

        </main>
    </div>
</div>
</body>
</html>
