package com.devblog.dto;

import lombok.Data;

@Data
public class ArticleDTO {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private Long categoryId;
    private String tags;
    private String coverImage;
    private Boolean published;
}