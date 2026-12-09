<?php
/* =========================================================
   Utilisateur connecté et atelier courant
   Lus dans la session, remplie à la connexion avec la réponse de l'API
   ========================================================= */
$compte = utilisateur_connecte();

$libellesRole = ['operateur' => 'Opérateur de l’atelier', 'livreur' => 'Livreur'];

$utilisateur = [
    'identifiant' => $compte['identifiant'],
    'role'        => $libellesRole[$compte['role']] ?? $compte['role'],
    'initiales'   => initiales(trim(($compte['prenom'] ?? '') . ' ' . ($compte['nom'] ?? $compte['identifiant']))),
];
$atelierCourant = $_SESSION['atelier'] ?? 'Atelier';
