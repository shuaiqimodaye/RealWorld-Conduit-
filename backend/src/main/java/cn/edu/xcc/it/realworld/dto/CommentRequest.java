package cn.edu.xcc.it.realworld.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommentRequest {
    @Data
    public static class Comment {
        @NotBlank(message = "body is required")
        private String body;
    }

    private Comment comment;
}
