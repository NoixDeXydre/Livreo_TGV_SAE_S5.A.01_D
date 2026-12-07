package fr.tgv.api.dto;

import fr.tgv.api.model.Article;

/*
 * Est utilisé en tant que mapper.
 */
public record ArticleDTO
        (
            String idReference,
            String designation,
            Integer poidsUnitaireG,
            Boolean actif
        ) {

    /** @return un mapper depuis un article */
    public static ArticleDTO from(Article article) {
        return new ArticleDTO(article.getIdReference(), article.getDesignation(),
                article.getPoidsUnitaireG(), article.isActif());
    }
}