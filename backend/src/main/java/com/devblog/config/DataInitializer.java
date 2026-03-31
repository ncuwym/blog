package com.devblog.config;

import com.devblog.entity.Article;
import com.devblog.entity.Category;
import com.devblog.repository.ArticleRepository;
import com.devblog.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;
    
    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            // Create categories
            Category frontend = new Category();
            frontend.setName("前端开发");
            frontend.setSlug("frontend");
            frontend.setDescription("关于前端技术的内容");
            categoryRepository.save(frontend);
            
            Category backend = new Category();
            backend.setName("后端开发");
            backend.setSlug("backend");
            backend.setDescription("关于后端技术的内容");
            categoryRepository.save(backend);
            
            Category devops = new Category();
            devops.setName("DevOps");
            devops.setSlug("devops");
            devops.setDescription("关于运维和部署的内容");
            categoryRepository.save(devops);
            
            // Create sample article
            Article article = new Article();
            article.setTitle("欢迎来到 DevBlog");
            article.setContent("# 欢迎来到 DevBlog\n\n这是一个使用 Vue 3 + Spring Boot + SQLite 构建的技术博客。\n\n## 功能特性\n\n- 文章展示与分类\n- Markdown 支持\n- 代码高亮\n- Gitalk 评论\n- 后台管理系统\n\n```java\npublic class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello, World!\");\n    }\n}\n```\n\n欢迎大家来访！");
            article.setSummary("这是一个使用 Vue 3 + Spring Boot + SQLite 构建的技术博客");
            article.setCategory(frontend);
            article.setTags("[\"Vue\", \"Java\"]");
            article.setCoverImage("https://picsum.photos/800/400");
            article.setPublished(true);
            article.setViews(0);
            
            articleRepository.save(article);
            
            System.out.println("Initial data seeded successfully!");
        }
    }
}