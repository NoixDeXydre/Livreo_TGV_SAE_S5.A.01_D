<?php
define('API_URL', rtrim(getenv('LIVREO_API_URL') ?: 'http://localhost:8080', '/'));

/**
 * Appelle l'API et renvoie le JSON décodé (null si la réponse n'a pas de corps).
 * $basic (« identifiant:mot de passe ») part dans l'en-tête Authorization, jamais dans l'URL.
 * Lance une RuntimeException affichable ; son code est le statut HTTP, ou 0 si le serveur est injoignable.
 */
function appel_api(string $methode, string $chemin, ?array $corps = null, ?string $basic = null): mixed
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
    if ($basic !== null) {
        $options[CURLOPT_USERPWD] = $basic;
    }

    $curl = curl_init(API_URL . $chemin);
    curl_setopt_array($curl, $options);
    $reponse = curl_exec($curl);
    $statut  = curl_getinfo($curl, CURLINFO_RESPONSE_CODE);

    if ($reponse === false) {
        throw new RuntimeException('Le serveur Livreo est injoignable.');
    }
    if ($statut >= 400) {
        throw new RuntimeException("Le serveur Livreo a refusé la demande (erreur $statut).", $statut);
    }

    return json_decode($reponse, true);
}

// Liste d'une ressource, indexée par $cle (l'id par défaut)
function lister_api(string $chemin, string $cle = 'id'): array
{
    $index = [];
    foreach (appel_api('GET', $chemin) ?? [] as $element) {
        $index[$element[$cle]] = $element;
    }

    return $index;
}

function numero_bon(int $id): string
{
    return 'BL-' . str_pad((string) $id, 4, '0', STR_PAD_LEFT);
}
