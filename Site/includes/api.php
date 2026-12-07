<?php
// Adresse de l'API : modifiable par la variable d'environnement LIVREO_API_URL
define('API_URL', rtrim(getenv('LIVREO_API_URL') ?: 'http://localhost:8080', '/'));

// Appelle l'API et renvoie le JSON décodé (null si pas de corps).
// En cas de problème, lance une RuntimeException dont le message peut être affiché.
function appel_api(string $methode, string $chemin, ?array $corps = null): mixed
{
    $options = [
        CURLOPT_CUSTOMREQUEST  => $methode,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_CONNECTTIMEOUT => 3,
        CURLOPT_TIMEOUT        => 10,
        CURLOPT_HTTPHEADER     => ['Content-Type: application/json'],
    ];
    if ($corps !== null) {
        $options[CURLOPT_POSTFIELDS] = json_encode($corps);
    }

    $curl = curl_init(API_URL . $chemin);
    curl_setopt_array($curl, $options);
    $reponse = curl_exec($curl);
    $statut  = curl_getinfo($curl, CURLINFO_RESPONSE_CODE);

    if ($reponse === false) {
        throw new RuntimeException('Le serveur Livreo est injoignable.');
    }
    if ($statut >= 400) {
        throw new RuntimeException("Le serveur Livreo a refusé la demande (erreur $statut).");
    }

    return json_decode($reponse, true);
}
