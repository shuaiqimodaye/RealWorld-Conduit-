package cn.edu.xcc.it.realworld.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreateArticleRequest {
    @Data
    public static class Article {
        @NotBlank(message = "title is required")
        private String title;

        @NotBlank(message = "description is required")
        private String description;

        @NotBlank(message = "body is required")
        private String body;

        private List<String> tagList;
    }

    private Article article;
}
