package cn.edu.xcc.it.realworld.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SingleArticleResponse {
    private Article article;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Article {
        private String slug;
        private String title;
        private String description;
        private String body;
        private List<String> tagList;
        private String createdAt;
        private String updatedAt;
        private boolean favorited;
        private int favoritesCount;
        private ProfileResponse author;
    }
}
