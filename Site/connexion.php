<?php
require __DIR__ . '/includes/authentification.php';

if (utilisateur_connecte()) {
    header('Location: pages/tableau-de-bord.php');
    exit;
}

$erreur = null;
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // Jeton anti-CSRF : il doit correspondre à celui donné avec le formulaire
    if (!hash_equals($_SESSION['csrf'] ?? '', $_POST['csrf'] ?? '')) {
        $erreur = 'Le formulaire a expiré. Réessayez.';
    } else {
        $erreur = se_connecter(trim($_POST['identifiant'] ?? ''), $_POST['mot-de-passe'] ?? '');
        if ($erreur === null) {
            header('Location: pages/tableau-de-bord.php');
            exit;
        }
    }
}

$_SESSION['csrf'] = bin2hex(random_bytes(16));
// Si un message d'erreur s'affiche, il prend le rang 3 de l'animation d'arrivée et les éléments suivants sont décalés d'un rang
$decalage = $erreur ? 1 : 0;
$e = fn (string $t): string => htmlspecialchars($t, ENT_QUOTES, 'UTF-8');
?>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <!-- Seules les ressources du site sont autorisées (aucun CDN, aucune police externe) -->
    <meta http-equiv="Content-Security-Policy" content="default-src 'self'; img-src 'self' data:; object-src 'none'; base-uri 'self'; form-action 'self'">
    <meta name="referrer" content="no-referrer">
    <title>Connexion · T.G.V Atelier</title>

    <link rel="preload" as="image" href="assets/images/chariot.webp" type="image/webp" fetchpriority="high">

    <link rel="stylesheet" href="vendor/bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet" href="css/commun.css">
    <link rel="stylesheet" href="css/pages/connexion.css">
    <script src="vendor/bootstrap/js/bootstrap.bundle.min.js" defer></script>
</head>
<body>
    <div class="connexion d-flex min-vh-100">

        <!-- Colonne gauche : formulaire de connexion -->
        <main class="connexion__principal d-flex align-items-center justify-content-center py-4 py-md-5">
            <div class="connexion__carte w-100 d-flex flex-column gap-4">

                <header class="d-flex flex-column gap-3">
                    <span class="pastille-icone revele revele--1">
                        <svg width="34" height="34" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <path d="M2 6h12v10H2z"></path>
                            <path d="M14 9h4.5L22 12.5V16h-8"></path>
                            <circle cx="6" cy="17.5" r="1.8"></circle>
                            <circle cx="17.5" cy="17.5" r="1.8"></circle>
                        </svg>
                    </span>
                    <h1 class="titre-l revele revele--2">T.G.V Atelier</h1>
                    <p class="texte-m texte-secondaire revele revele--3">Connectez-vous pour gérer les clients, les commandes et les livraisons.</p>
                </header>

                <form class="d-flex flex-column gap-4" action="connexion.php" method="post">
                    <input type="hidden" name="csrf" value="<?= $e($_SESSION['csrf']) ?>">

                    <?php if ($erreur): ?>
                        <div class="bandeau bandeau--avertissement revele revele--4" role="alert">
                            <span class="bandeau__texte"><?= $e($erreur) ?></span>
                        </div>
                    <?php endif; ?>

                    <div class="champ revele revele--<?= 4 + $decalage ?>">
                        <label class="champ__libelle" for="identifiant">Identifiant</label>
                        <input class="champ__saisie" id="identifiant" name="identifiant" type="text" placeholder="op.martin" autocomplete="username" value="<?= $e($_POST['identifiant'] ?? '') ?>" required>
                    </div>

                    <div class="champ champ--avec-action revele revele--<?= 5 + $decalage ?>">
                        <label class="champ__libelle" for="mot-de-passe">Mot de passe</label>
                        <input class="champ__saisie" id="mot-de-passe" name="mot-de-passe" type="password" placeholder="••••••••" autocomplete="current-password" required>
                        <span class="champ__action">
                            <button class="bouton-icone" type="button" aria-label="Afficher le mot de passe">
                                <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                    <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z"></path>
                                    <circle cx="12" cy="12" r="3"></circle>
                                </svg>
                            </button>
                        </span>
                    </div>

                    <label class="case revele revele--<?= 6 + $decalage ?>">
                        <input class="form-check-input" type="checkbox" name="rester-connecte">
                        Rester connecté sur ce poste
                    </label>

                    <button class="btn btn-primary btn-grand w-100 revele revele--<?= 7 + $decalage ?>" type="submit">Se connecter</button>
                </form>

                <p class="texte-s texte-secondaire revele revele--<?= 8 + $decalage ?>">Interface Atelier · accès réservé au personnel de l’atelier</p>
            </div>
        </main>

        <!-- Colonne droite : illustration -->
        <aside class="connexion__illustration d-none d-lg-flex flex-column align-items-center justify-content-center gap-4 p-5">

            <div class="connexion__chariot">
                <div class="connexion__chariot-charge">
                    <picture>
                        <source srcset="assets/images/chariot.webp" type="image/webp">
                        <img class="connexion__image" src="assets/images/Chariot%20chargé%20de%20colis%20étiquetés.png" width="1120" height="747" alt="Chariot chargé de colis : les plus lourds en bas, les plus légers au sommet" fetchpriority="high">
                    </picture>
                </div>
            </div>

            <p class="connexion__legende text-center texte-m texte-secondaire">Les colis les plus lourds au fond du plateau, les plus légers au sommet : l’ordre de chargement commande l’ordre de livraison.</p>
        </aside>

    </div>

    <!-- Flou de mouvement -->
    <svg class="connexion__filtres" width="0" height="0" aria-hidden="true" focusable="false">
        <filter id="flou-mouvement" x="-25%" y="0" width="150%" height="100%" color-interpolation-filters="sRGB">
            <feGaussianBlur stdDeviation="0.3 0">
                <animate attributeName="stdDeviation" begin="0.2s" dur="0.6s" fill="freeze"
                         values="28 0; 14 0; 3 0; 0.3 0" keyTimes="0; 0.25; 0.6; 1"
                         calcMode="spline" keySplines="0.3 0 0.7 1; 0.3 0 0.7 1; 0.3 0 0.7 1"></animate>
            </feGaussianBlur>
        </filter>
    </svg>
</body>
</html>
