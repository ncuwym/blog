package com.devblog.repository;

import com.devblog.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    
    Page<Article> findByPublishedTrue(Pageable pageable);
    
    Page<Article> findByPublishedTrueAndCategorySlug(String categorySlug, Pageable pageable);
    
    @Query("SELECT a FROM Article a LEFT JOIN a.category c WHERE a.published = true ORDER BY a.views DESC")
    Page<Article> findTopByViews(Pageable pageable);
    
    @Modifying
    @Query("UPDATE Article a SET a.views = a.views + 1 WHERE a.id = :id")
    void incrementViews(@Param("id") Long id);
}