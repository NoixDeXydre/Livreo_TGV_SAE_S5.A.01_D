package fr.tgv.api.dto;

public record UtilisateurDTO(
        long idUtilisateur,
        String identifiant,
        String mdp,
        String role,
        String nom,
        String prenom,
        boolean actif

) {
}
