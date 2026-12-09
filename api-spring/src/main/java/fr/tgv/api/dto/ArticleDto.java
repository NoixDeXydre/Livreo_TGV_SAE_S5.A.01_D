package fr.tgv.api.dto;

import fr.tgv.api.model.Article;

/*
 * Est utilisé en tant que mapper.
 */
public record ArticleDto
        (
            String idReference,
            String designation,
            Integer poidsUnitaireG,
            Boolean actif
        ) {

    /** @return un mapper depuis un article */
    public static ArticleDto from(Article article) {
        return new ArticleDto(article.getIdReference(), article.getDesignation(),
                article.getPoidsUnitaireG(), article.isActif());
    }
}