<?php
/* =========================================================
   Session de l'opérateur connecté
   La session ne contient que ce que l'API renvoie à la
   connexion (jamais le mot de passe).
   ========================================================= */
if (session_status() === PHP_SESSION_NONE) {
    session_set_cookie_params([
        'httponly' => true,
        'samesite' => 'Lax',
        'secure'   => !empty($_SERVER['HTTPS']),
    ]);
    session_start();
}

// Utilisateur connecté, ou null
function utilisateur_connecte(): ?array
{
    return $_SESSION['utilisateur'] ?? null;
}

// À appeler en tête de chaque page protégée (les pages sont dans pages/)
function exiger_connexion(): void
{
    if (!utilisateur_connecte()) {
        header('Location: ../connexion.php');
        exit;
    }
}
