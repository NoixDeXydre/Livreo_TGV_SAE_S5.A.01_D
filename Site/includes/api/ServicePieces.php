<?php
/* =========================================================
   Accès aux pièces (/pieces)
   Champs attendus en écriture (PieceDto) : numero, idCommande,
   referenceArticle, etat, idColis, dateFabrication
   ========================================================= */
final class ServicePieces extends ServiceRessource
{
    protected function chemin(): string
    {
        return 'pieces';
    }
}
