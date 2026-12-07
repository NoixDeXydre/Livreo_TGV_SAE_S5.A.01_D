<?php
/* =========================================================
   Configuration de l'accès à l'API Livreo
   Chaque valeur peut être surchargée par une variable
   d'environnement (Docker, Apache SetEnv, etc.) sans toucher
   au code.
   ========================================================= */
return [
    // Adresse de l'API Spring, sans « / » final
    'url_base'        => rtrim(getenv('LIVREO_API_URL') ?: 'http://localhost:8080', '/'),

    // Délais en secondes : connexion au serveur, puis réponse complète
    'delai_connexion' => (int) (getenv('LIVREO_API_DELAI_CONNEXION') ?: 3),
    'delai_reponse'   => (int) (getenv('LIVREO_API_DELAI_REPONSE') ?: 10),

    // Proxy HTTP éventuel, par exemple « 193.54.203.134:8080 » à l'IUT ; vide = aucun
    'proxy'           => getenv('LIVREO_API_PROXY') ?: null,
];
