<?php
require_once __DIR__ . '/api.php';
require_once __DIR__ . '/session.php';

// Renvoie null si la connexion est acceptée, sinon le message à afficher
function se_connecter(string $identifiant, string $motDePasse): ?string
{
    if ($identifiant === '' || $motDePasse === '') {
        return 'Saisissez votre identifiant et votre mot de passe.';
    }

    // L'en-tête Basic sépare identifiant et mot de passe par « : »
    if (str_contains($identifiant, ':')) {
        return 'Identifiant ou mot de passe incorrect.';
    }

    try {
        $utilisateur = appel_api('GET', '/utilisateurs/connexion', null, $identifiant . ':' . $motDePasse);
    } catch (RuntimeException $e) {
        // L'API ne distingue pas identifiant inconnu, mauvais mot de passe et compte désactivé
        return $e->getCode() === 401 ? 'Identifiant ou mot de passe incorrect.' : $e->getMessage();
    }

    if (($utilisateur['role'] ?? '') !== 'operateur') {
        return 'Ce compte n’a pas accès à l’interface de l’atelier.';
    }

    session_regenerate_id(true);
    $_SESSION['utilisateur'] = $utilisateur;
    $_SESSION['atelier']     = atelier_par_defaut();

    return null;
}

// Nom du point de départ par défaut ; « Atelier » si l'API n'en donne pas
function atelier_par_defaut(): string
{
    try {
        foreach (appel_api('GET', '/points-depart') ?? [] as $point) {
            if (!empty($point['estDefaut']) && !empty($point['actif'])) {
                return $point['nom'];
            }
        }
    } catch (RuntimeException) {
    }

    return 'Atelier';
}

function se_deconnecter(): void
{
    $_SESSION = [];
    if (ini_get('session.use_cookies')) {
        $cookie = session_get_cookie_params();
        setcookie(session_name(), '', [
            'expires'  => time() - 3600,
            'path'     => $cookie['path'],
            'domain'   => $cookie['domain'],
            'secure'   => $cookie['secure'],
            'httponly' => true,
            'samesite' => 'Lax',
        ]);
    }
    session_destroy();
}
