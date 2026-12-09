<?php
/* =========================================================
   Connexion à l'API : vérification des identifiants
   ========================================================= */
require_once __DIR__ . '/api.php';
require_once __DIR__ . '/session.php';

// Renvoie null si la connexion est acceptée, sinon le message à afficher
function se_connecter(string $identifiant, string $motDePasse): ?string
{
    if ($identifiant === '' || $motDePasse === '') {
        return 'Saisissez votre identifiant et votre mot de passe.';
    }

    // Le format Basic sépare l'identifiant du mot de passe par « : » : un identifiant n'en contient donc jamais
    if (str_contains($identifiant, ':')) {
        return 'Identifiant ou mot de passe incorrect.';
    }

    try {
        $utilisateur = appel_api('GET', '/utilisateurs/connexion', null, $identifiant . ':' . $motDePasse);
    } catch (RuntimeException $e) {
        // 401 : identifiant inconnu, mauvais mot de passe ou compte désactivé (l'API ne précise pas lequel)
        return $e->getCode() === 401 ? 'Identifiant ou mot de passe incorrect.' : $e->getMessage();
    }

    // Cette interface est celle de l'atelier ; les livreurs utilisent l'application mobile
    if (($utilisateur['role'] ?? '') !== 'operateur') {
        return 'Ce compte n’a pas accès à l’interface de l’atelier.';
    }

    session_regenerate_id(true);
    $_SESSION['utilisateur'] = $utilisateur;
    $_SESSION['atelier']     = atelier_par_defaut();

    return null;
}

// Nom du point de départ par défaut (l'atelier), ou « Atelier » si l'API n'en donne pas
function atelier_par_defaut(): string
{
    try {
        foreach (appel_api('GET', '/points-depart') ?? [] as $point) {
            if (!empty($point['estDefaut']) && !empty($point['actif'])) {
                return $point['nom'];
            }
        }
    } catch (RuntimeException $e) {
    }

    return 'Atelier';
}

function se_deconnecter(): void
{
    $_SESSION = [];
    if (ini_get('session.use_cookies')) {
        $p = session_get_cookie_params();
        setcookie(session_name(), '', ['expires' => time() - 3600, 'path' => $p['path'], 'domain' => $p['domain'],
                                       'secure' => $p['secure'], 'httponly' => true, 'samesite' => 'Lax']);
    }
    session_destroy();
}
