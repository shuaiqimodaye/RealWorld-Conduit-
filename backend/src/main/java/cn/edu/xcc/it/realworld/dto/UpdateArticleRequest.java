package cn.edu.xcc.it.realworld.dto;

import lombok.Data;

import java.util.List;

@Data
public class UpdateArticleRequest {
    @Data
    public static class Article {
        private String title;
        private String description;
        private String body;
        private List<String> tagList;
    }

    private Article article;
}
