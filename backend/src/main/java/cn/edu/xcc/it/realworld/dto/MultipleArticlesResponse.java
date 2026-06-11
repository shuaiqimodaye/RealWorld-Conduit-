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
public class MultipleArticlesResponse {
    private List<SingleArticleResponse.Article> articles;
    private int articlesCount;
}
