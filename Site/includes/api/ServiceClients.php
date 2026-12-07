<?php
/* =========================================================
   Accès aux clients (/clients)
   Champs attendus en écriture (ClientDto) : nom, prenom,
   telephone, email, idLieu, actif
   ========================================================= */
final class ServiceClients extends ServiceRessource
{
    protected function chemin(): string
    {
        return 'clients';
    }
}
