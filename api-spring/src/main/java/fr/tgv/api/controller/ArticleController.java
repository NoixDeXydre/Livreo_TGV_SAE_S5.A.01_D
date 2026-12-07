package fr.tgv.api.controller;

import fr.tgv.api.dto.ArticleDto;
import fr.tgv.api.request.ArticleRequest;
import fr.tgv.api.service.ArticleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @PostMapping
    public ResponseEntity<ArticleDto> createArticle(@RequestBody ArticleRequest articleRequest) {

        try {

            ArticleDto articleDto = articleService.createArticle(articleRequest);
            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(articleDto.idReference())
                    .toUri();
            return ResponseEntity.created(location).body(articleDto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<ArticleDto>> getArticles(
            @RequestParam(defaultValue = "true") boolean actifs) {

        return ResponseEntity.ok(articleService.getArticles(actifs));
    }

    @GetMapping("/{reference}")
    public ResponseEntity<ArticleDto> getArticle(
            @PathVariable String reference) {

        return ResponseEntity.of(articleService.getArticle(reference));
    }

    @DeleteMapping("/{reference}")
    public ResponseEntity<Void> deleteArticle(
            @PathVariable String reference) {

        return articleService.deleteArticle(reference)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
