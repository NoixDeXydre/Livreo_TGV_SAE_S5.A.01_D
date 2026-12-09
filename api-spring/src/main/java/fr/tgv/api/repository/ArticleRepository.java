package fr.tgv.api.repository;

import fr.tgv.api.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, String> {

    List<Article> findAllByActifTrue();
}
