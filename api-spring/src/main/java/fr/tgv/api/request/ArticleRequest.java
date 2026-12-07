package fr.tgv.api.request;

public record ArticleRequest(
        String idReference,
        String designation,
        Integer poidsUnitaireG,
        Boolean actif) {
}