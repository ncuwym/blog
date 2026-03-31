package com.devblog.service;

import com.devblog.entity.Article;
import com.devblog.entity.Category;
import com.devblog.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ArticleService {
    
    private final ArticleRepository articleRepository;
    private final CategoryService categoryService;
    
    public Page<Article> findAll(int page, int limit, String categorySlug) {
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        if (categorySlug != null && !categorySlug.isEmpty()) {
            return articleRepository.findByPublishedTrueAndCategorySlug(categorySlug, pageable);
        }
        return articleRepository.findByPublishedTrue(pageable);
    }
    
    public Article findById(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found"));
        
        return article;
    }
    
    @Transactional
    public void incrementViews(Long id) {
        articleRepository.incrementViews(id);
    }
    
    public long getTotalCount(String categorySlug) {
        if (categorySlug != null && !categorySlug.isEmpty()) {
            Category category = categoryService.findBySlug(categorySlug);
            return articleRepository.findByPublishedTrueAndCategorySlug(categorySlug, Pageable.unpaged()).getTotalElements();
        }
        return articleRepository.findByPublishedTrue(Pageable.unpaged()).getTotalElements();
    }
    
    @Transactional
    public Article create(Article article) {
        if (article.getCategory() != null && article.getCategory().getId() != null) {
            article.setCategory(categoryService.findById(article.getCategory().getId()));
        }
        return articleRepository.save(article);
    }
    
    @Transactional
    public Article update(Long id, Article article) {
        Article existing = findById(id);
        existing.setTitle(article.getTitle());
        existing.setContent(article.getContent());
        existing.setSummary(article.getSummary());
        existing.setTags(article.getTags());
        existing.setCoverImage(article.getCoverImage());
        existing.setPublished(article.getPublished());
        
        if (article.getCategory() != null && article.getCategory().getId() != null) {
            existing.setCategory(categoryService.findById(article.getCategory().getId()));
        } else {
            existing.setCategory(null);
        }
        
        return articleRepository.save(existing);
    }
    
    @Transactional
    public void delete(Long id) {
        articleRepository.deleteById(id);
    }
}