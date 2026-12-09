<?php
if (session_status() === PHP_SESSION_NONE) {
    session_set_cookie_params([
        'httponly' => true,
        'samesite' => 'Lax',
        'secure'   => !empty($_SERVER['HTTPS']),
    ]);
    session_start();
}

function utilisateur_connecte(): ?array
{
    return $_SESSION['utilisateur'] ?? null;
}

// À appeler en tête de chaque page protégée (elles sont toutes dans pages/)
function exiger_connexion(): void
{
    if (!utilisateur_connecte()) {
        header('Location: ../connexion.php');
        exit;
    }
}
