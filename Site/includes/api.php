<?php
/* =========================================================
   Point d'entrée de la couche API
   Une page fait : require __DIR__ . '/includes/api.php';
   puis appelle serviceClients()->lister(), etc., dans un
   try / catch (ApiException $e).
   ========================================================= */
require_once __DIR__ . '/api/ApiException.php';
require_once __DIR__ . '/api/ClientApi.php';
require_once __DIR__ . '/api/ServiceRessource.php';
require_once __DIR__ . '/api/ServiceClients.php';
require_once __DIR__ . '/api/ServicePieces.php';

function serviceClients(): ServiceClients
{
    static $service = null;

    return $service ??= new ServiceClients(ClientApi::instance());
}

function servicePieces(): ServicePieces
{
    static $service = null;

    return $service ??= new ServicePieces(ClientApi::instance());
}

// Journalise le détail technique et renvoie la phrase à afficher à l'opérateur
function erreur_api(ApiException $e): string
{
    error_log($e->detailTechnique());

    return $e->messageUtilisateur();
}
