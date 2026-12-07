<?php
/* =========================================================
   Erreur levée par la couche d'accès à l'API
   Le type permet aux pages de réagir sans analyser le texte ;
   messageUtilisateur() donne une phrase affichable telle quelle.
   ========================================================= */
class ApiException extends RuntimeException
{
    public const CONNEXION        = 'connexion';         // serveur injoignable (éteint, mauvaise adresse, réseau coupé)
    public const DELAI            = 'delai';             // le serveur ne répond pas à temps
    public const REQUETE_INVALIDE = 'requete_invalide';  // 400 : données refusées par l'API
    public const INTROUVABLE      = 'introuvable';       // 404
    public const CONFLIT          = 'conflit';           // 409 : règle métier non respectée
    public const SERVEUR          = 'serveur';           // 5xx : erreur interne de l'API
    public const REPONSE_INVALIDE = 'reponse_invalide';  // corps qui n'est pas du JSON lisible
    public const INATTENDUE       = 'inattendue';        // tout autre code HTTP

    private const MESSAGES = [
        self::CONNEXION        => 'Le serveur Livreo est injoignable. Vérifiez qu’il est démarré et que le réseau fonctionne.',
        self::DELAI            => 'Le serveur Livreo met trop de temps à répondre. Réessayez dans quelques instants.',
        self::REQUETE_INVALIDE => 'Les informations envoyées ont été refusées par le serveur. Vérifiez la saisie.',
        self::INTROUVABLE      => 'L’élément demandé n’existe pas ou a été supprimé.',
        self::CONFLIT          => 'L’opération est impossible dans l’état actuel des données.',
        self::SERVEUR          => 'Le serveur Livreo a rencontré une erreur interne. Réessayez plus tard.',
        self::REPONSE_INVALIDE => 'La réponse du serveur Livreo est illisible.',
        self::INATTENDUE       => 'Le serveur Livreo a renvoyé une réponse inattendue.',
    ];

    public function __construct(
        private readonly string $type,
        string $detail,
        private readonly ?int $statutHttp = null,
        private readonly string $methode = '',
        private readonly string $url = '',
        ?Throwable $precedente = null
    ) {
        parent::__construct($detail, $statutHttp ?? 0, $precedente);
    }

    public function getType(): string
    {
        return $this->type;
    }

    public function getStatutHttp(): ?int
    {
        return $this->statutHttp;
    }

    // Phrase destinée à l'opérateur : jamais de détail technique
    public function messageUtilisateur(): string
    {
        return self::MESSAGES[$this->type] ?? self::MESSAGES[self::INATTENDUE];
    }

    // Ligne destinée aux journaux (error_log) : méthode, URL, code et cause
    public function detailTechnique(): string
    {
        return sprintf(
            '[API %s] %s %s%s : %s',
            $this->type,
            $this->methode,
            $this->url,
            $this->statutHttp !== null ? ' (HTTP ' . $this->statutHttp . ')' : '',
            $this->getMessage()
        );
    }
}
