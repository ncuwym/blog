package com.devblog.controller;

import com.devblog.dto.ArticleDTO;
import com.devblog.entity.Article;
import com.devblog.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {
    
    private final ArticleService articleService;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String category) {
        
        Page<Article> articlePage = articleService.findAll(page, limit, category);
        
        Map<String, Object> response = new HashMap<>();
        response.put("articles", articlePage.getContent().stream().map(this::toMap).toList());
        response.put("total", articlePage.getTotalElements());
        response.put("page", page);
        response.put("limit", limit);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Article> get(@PathVariable Long id) {
        Article article = articleService.findById(id);
        return ResponseEntity.ok(toMapFull(article));
    }
    
    @PostMapping
    public ResponseEntity<Article> create(@RequestBody Article article) {
        Article created = articleService.create(article);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Article> update(@PathVariable Long id, @RequestBody Article article) {
        Article updated = articleService.update(id, article);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        return ResponseEntity.ok().build();
    }
    
    private Map<String, Object> toMap(Article article) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", article.getId());
        map.put("title", article.getTitle());
        map.put("content", article.getContent());
        map.put("summary", article.getSummary());
        map.put("tags", article.getTags());
        map.put("cover_image", article.getCoverImage());
        map.put("views", article.getViews());
        map.put("created_at", article.getCreatedAt());
        map.put("updated_at", article.getUpdatedAt());
        map.put("published", article.getPublished());
        
        if (article.getCategory() != null) {
            map.put("category_id", article.getCategory().getId());
            map.put("category_name", article.getCategory().getName());
            map.put("category_slug", article.getCategory().getSlug());
        }
        
        return map;
    }
    
    private Article toMapFull(Article article) {
        if (article.getCategory() != null) {
            article.setCategoryName(article.getCategory().getName());
            article.setCategorySlug(article.getCategory().getSlug());
        }
        return article;
    }
}