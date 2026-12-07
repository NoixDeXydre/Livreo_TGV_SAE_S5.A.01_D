package fr.tgv.api.service;

import fr.tgv.api.dto.ArticleDto;
import fr.tgv.api.model.Article;
import fr.tgv.api.repository.ArticleRepository;
import fr.tgv.api.request.ArticleRequest;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;

    public ArticleService(ArticleRepository articleRepository)
    {
        this.articleRepository = articleRepository;
    }

    @Transactional
    public ArticleDto createArticle(ArticleRequest req) {

        if (req == null || req.idReference() == null
                || req.idReference().isBlank()) {
            throw new IllegalArgumentException("Référence obligatoire");
        }

        if (articleRepository.existsById(req.idReference())) {
            throw new IllegalStateException("Référence déjà utilisée");
        }

        Article article = new Article();
        article.setIdReference(req.idReference());
        article.setActif(true);
        appliquer(article, req);
        return ArticleDto.from(articleRepository.save(article));
    }

    @Transactional
    public List<ArticleDto> getArticles(boolean actifsSeulement) {

        List<Article> articles = actifsSeulement
                ? articleRepository.findAllByActifTrue()
                : articleRepository.findAll();
        return articles.stream().map(ArticleDto::from).toList();
    }

    @Transactional
    public Optional<ArticleDto> getArticle(String reference) {

        return articleRepository.findById(reference)
                .map(ArticleDto::from);
    }

    /*
     * Suppression logique : des pièces peuvent encore référencer
     * l'article, un DELETE SQL serait refusé par la clé étrangère.
     */
    @Transactional
    public boolean deleteArticle(String reference) {

        return articleRepository.findById(reference)
                .map(article -> {
                    article.setActif(false);
                    return true;
                })
                .orElse(false);
    }

    /* La référence (clé primaire) n'est jamais modifiée ici */
    private void appliquer(Article article, ArticleRequest req) {

        if (req.designation() != null) {
            article.setDesignation(req.designation());
        }

        if (req.poidsUnitaireG() != null) {
            article.setPoidsUnitaireG(req.poidsUnitaireG());
        }

        if (req.actif() != null) {
            article.setActif(req.actif());
        }
    }
}