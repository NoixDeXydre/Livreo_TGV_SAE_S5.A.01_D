<?php
/* =========================================================
   Client HTTP générique de l'API Livreo (cURL + JSON)
   1. Réponse
   2. Client : get / post / patch / delete
   Les services (ServiceClients, ServicePieces…) s'appuient
   dessus ; les pages n'appellent jamais cURL directement.
   ========================================================= */


/* ---------- 1. Réponse ---------- */
final class ReponseApi
{
    public function __construct(
        public readonly int $statut,
        public readonly mixed $donnees,   // JSON décodé en tableaux associatifs, null si corps vide
        public readonly array $entetes    // noms en minuscules
    ) {
    }

    // L'API répond 201 sans corps, avec l'adresse de la ressource dans « Location » : /clients/12 → 12
    public function idCree(): ?int
    {
        $location = $this->entetes['location'] ?? '';

        return preg_match('~/(\d+)/?$~', $location, $m) ? (int) $m[1] : null;
    }
}


/* ---------- 2. Client ---------- */
final class ClientApi
{
    private static ?ClientApi $instance = null;

    public function __construct(
        private readonly string $urlBase,
        private readonly int $delaiConnexion = 3,
        private readonly int $delaiReponse = 10,
        private readonly ?string $proxy = null
    ) {
        if (!extension_loaded('curl')) {
            throw new LogicException('L’extension PHP cURL est requise pour appeler l’API Livreo.');
        }
    }

    // Instance unique par requête PHP, construite depuis config.php
    public static function instance(): self
    {
        if (self::$instance === null) {
            $config = require __DIR__ . '/config.php';
            self::$instance = new self(
                $config['url_base'],
                $config['delai_connexion'],
                $config['delai_reponse'],
                $config['proxy']
            );
        }

        return self::$instance;
    }

    public function get(string $chemin, array $parametres = []): ReponseApi
    {
        if ($parametres) {
            $chemin .= '?' . http_build_query($parametres);
        }

        return $this->envoyer('GET', $chemin);
    }

    public function post(string $chemin, array $corps): ReponseApi
    {
        return $this->envoyer('POST', $chemin, $corps);
    }

    public function patch(string $chemin, array $corps): ReponseApi
    {
        return $this->envoyer('PATCH', $chemin, $corps);
    }

    public function delete(string $chemin): ReponseApi
    {
        return $this->envoyer('DELETE', $chemin);
    }

    /**
     * Envoie la requête et renvoie la réponse si le code est 2xx.
     * Toute autre issue lève une ApiException typée.
     */
    private function envoyer(string $methode, string $chemin, ?array $corps = null): ReponseApi
    {
        $url     = $this->urlBase . '/' . ltrim($chemin, '/');
        $entetes = [];

        $options = [
            CURLOPT_CUSTOMREQUEST  => $methode,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_CONNECTTIMEOUT => $this->delaiConnexion,
            CURLOPT_TIMEOUT        => $this->delaiReponse,
            CURLOPT_HTTPHEADER     => ['Accept: application/json'],
            // Récupère les en-têtes un par un (utile pour « Location »)
            CURLOPT_HEADERFUNCTION => function ($curl, string $ligne) use (&$entetes): int {
                $morceaux = explode(':', $ligne, 2);
                if (count($morceaux) === 2) {
                    $entetes[strtolower(trim($morceaux[0]))] = trim($morceaux[1]);
                }

                return strlen($ligne);
            },
        ];

        if ($corps !== null) {
            $options[CURLOPT_POSTFIELDS]   = json_encode($corps, JSON_THROW_ON_ERROR | JSON_UNESCAPED_UNICODE);
            $options[CURLOPT_HTTPHEADER][] = 'Content-Type: application/json';
        }

        if ($this->proxy) {
            $options[CURLOPT_PROXY] = $this->proxy;
        }

        $curl = curl_init($url);
        curl_setopt_array($curl, $options);
        $brut    = curl_exec($curl);
        $errno   = curl_errno($curl);
        $erreur  = curl_error($curl);
        $statut  = (int) curl_getinfo($curl, CURLINFO_RESPONSE_CODE);

        // Aucune réponse HTTP : problème réseau ou délai dépassé
        if ($errno !== 0) {
            $type = $errno === CURLE_OPERATION_TIMEDOUT ? ApiException::DELAI : ApiException::CONNEXION;
            throw new ApiException($type, $erreur, null, $methode, $url);
        }

        $donnees = $this->decoder((string) $brut, $statut, $methode, $url);

        if ($statut >= 200 && $statut < 300) {
            return new ReponseApi($statut, $donnees, $entetes);
        }

        throw new ApiException(
            self::typeSelonStatut($statut),
            self::messageServeur($donnees) ?? 'Réponse HTTP ' . $statut,
            $statut,
            $methode,
            $url
        );
    }

    private function decoder(string $brut, int $statut, string $methode, string $url): mixed
    {
        if (trim($brut) === '') {
            return null;
        }

        try {
            return json_decode($brut, true, 512, JSON_THROW_ON_ERROR);
        } catch (JsonException $e) {
            // Une page d'erreur HTML sur un code d'échec reste une erreur HTTP, pas un JSON invalide
            if ($statut >= 400) {
                return null;
            }
            throw new ApiException(ApiException::REPONSE_INVALIDE, $e->getMessage(), $statut, $methode, $url, $e);
        }
    }

    private static function typeSelonStatut(int $statut): string
    {
        return match (true) {
            $statut === 400, $statut === 422 => ApiException::REQUETE_INVALIDE,
            $statut === 404                  => ApiException::INTROUVABLE,
            $statut === 409                  => ApiException::CONFLIT,
            $statut >= 500                   => ApiException::SERVEUR,
            default                          => ApiException::INATTENDUE,
        };
    }

    // Corps d'erreur par défaut de Spring Boot : { "status", "error", "message", "path" }
    private static function messageServeur(mixed $donnees): ?string
    {
        if (!is_array($donnees)) {
            return null;
        }

        return $donnees['message'] ?? $donnees['error'] ?? null;
    }
}
