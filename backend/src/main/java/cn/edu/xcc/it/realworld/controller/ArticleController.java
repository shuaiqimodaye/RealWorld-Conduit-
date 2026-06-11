package cn.edu.xcc.it.realworld.controller;

import cn.edu.xcc.it.realworld.dto.CreateArticleRequest;
import cn.edu.xcc.it.realworld.dto.UpdateArticleRequest;
import cn.edu.xcc.it.realworld.dto.MultipleArticlesResponse;
import cn.edu.xcc.it.realworld.dto.SingleArticleResponse;
import cn.edu.xcc.it.realworld.dto.SingleCommentResponse;
import cn.edu.xcc.it.realworld.dto.MultipleCommentsResponse;
import cn.edu.xcc.it.realworld.dto.CommentRequest;
import cn.edu.xcc.it.realworld.entity.User;
import cn.edu.xcc.it.realworld.service.ArticleService;
import cn.edu.xcc.it.realworld.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;
    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<SingleArticleResponse> createArticle(
            @Valid @RequestBody CreateArticleRequest request,
            @AuthenticationPrincipal User currentUser) {
        CreateArticleRequest.Article data = request.getArticle();
        SingleArticleResponse response = articleService.createArticle(
                data.getTitle(), data.getDescription(), data.getBody(), data.getTagList(), currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{slug}")
    public ResponseEntity<SingleArticleResponse> getArticle(
            @PathVariable String slug,
            @AuthenticationPrincipal User currentUser) {
        SingleArticleResponse response = articleService.getArticle(slug, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<MultipleArticlesResponse> listArticles(
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String favorited,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "0") int offset,
            @AuthenticationPrincipal User currentUser) {
        MultipleArticlesResponse response = articleService.listArticles(
                tag, author, favorited, limit, offset, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/feed")
    public ResponseEntity<MultipleArticlesResponse> feedArticles(
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "0") int offset,
            @AuthenticationPrincipal User currentUser) {
        MultipleArticlesResponse response = articleService.feedArticles(limit, offset, currentUser);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{slug}")
    public ResponseEntity<SingleArticleResponse> updateArticle(
            @PathVariable String slug,
            @RequestBody UpdateArticleRequest request,
            @AuthenticationPrincipal User currentUser) {
        UpdateArticleRequest.Article data = request.getArticle();
        SingleArticleResponse response = articleService.updateArticle(
                slug, data.getTitle(), data.getDescription(), data.getBody(), data.getTagList(), currentUser);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{slug}")
    public ResponseEntity<Void> deleteArticle(
            @PathVariable String slug,
            @AuthenticationPrincipal User currentUser) {
        articleService.deleteArticle(slug, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{slug}/favorite")
    public ResponseEntity<SingleArticleResponse> favoriteArticle(
            @PathVariable String slug,
            @AuthenticationPrincipal User currentUser) {
        SingleArticleResponse response = articleService.favoriteArticle(slug, currentUser);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{slug}/favorite")
    public ResponseEntity<SingleArticleResponse> unfavoriteArticle(
            @PathVariable String slug,
            @AuthenticationPrincipal User currentUser) {
        SingleArticleResponse response = articleService.unfavoriteArticle(slug, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{slug}/comments")
    public ResponseEntity<MultipleCommentsResponse> getComments(
            @PathVariable String slug,
            @AuthenticationPrincipal User currentUser) {
        MultipleCommentsResponse response = commentService.getComments(slug, currentUser);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{slug}/comments")
    public ResponseEntity<SingleCommentResponse> addComment(
            @PathVariable String slug,
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal User currentUser) {
        SingleCommentResponse response = commentService.addComment(
                slug, request.getComment().getBody(), currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{slug}/comments/{id}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable String slug,
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        commentService.deleteComment(slug, id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
