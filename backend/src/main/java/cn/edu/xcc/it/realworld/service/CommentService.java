package cn.edu.xcc.it.realworld.service;

import cn.edu.xcc.it.realworld.dto.ProfileResponse;
import cn.edu.xcc.it.realworld.dto.SingleCommentResponse;
import cn.edu.xcc.it.realworld.dto.MultipleCommentsResponse;
import cn.edu.xcc.it.realworld.entity.Article;
import cn.edu.xcc.it.realworld.entity.Comment;
import cn.edu.xcc.it.realworld.entity.User;
import cn.edu.xcc.it.realworld.exception.NotFoundException;
import cn.edu.xcc.it.realworld.exception.UnauthorizedException;
import cn.edu.xcc.it.realworld.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;
    private final FollowRepository followRepository;

    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

    @Transactional
    public SingleCommentResponse addComment(String slug, String body, User currentUser) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("article", "not found"));

        Comment comment = Comment.builder()
                .body(body)
                .author(currentUser)
                .article(article)
                .build();

        comment = commentRepository.save(comment);
        return toSingleCommentResponse(comment, currentUser);
    }

    public MultipleCommentsResponse getComments(String slug, User currentUser) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("article", "not found"));

        List<Comment> comments = commentRepository.findByArticleOrderByCreatedAtDesc(article);

        List<SingleCommentResponse.Comment> commentList = comments.stream()
                .map(c -> toCommentItem(c, currentUser))
                .collect(Collectors.toList());

        return MultipleCommentsResponse.builder().comments(commentList).build();
    }

    @Transactional
    public void deleteComment(String slug, Long commentId, User currentUser) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("article", "not found"));

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("comment", "not found"));

        if (!comment.getArticle().getId().equals(article.getId())) {
            throw new NotFoundException("comment", "not found in this article");
        }

        if (!comment.getAuthor().getId().equals(currentUser.getId()) &&
            !article.getAuthor().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("you can only delete your own comments");
        }

        commentRepository.delete(comment);
    }

    private SingleCommentResponse toSingleCommentResponse(Comment comment, User currentUser) {
        boolean following = currentUser != null &&
                followRepository.existsByFollowerAndFollowed(currentUser, comment.getAuthor());

        ProfileResponse author = ProfileResponse.builder()
                .username(comment.getAuthor().getUsername())
                .bio(comment.getAuthor().getBio())
                .image(comment.getAuthor().getImage())
                .following(following)
                .build();

        SingleCommentResponse.Comment commentItem = SingleCommentResponse.Comment.builder()
                .id(comment.getId())
                .body(comment.getBody())
                .createdAt(comment.getCreatedAt().format(ISO_FORMAT))
                .updatedAt(comment.getUpdatedAt().format(ISO_FORMAT))
                .author(author)
                .build();

        return SingleCommentResponse.builder().comment(commentItem).build();
    }

    private SingleCommentResponse.Comment toCommentItem(Comment comment, User currentUser) {
        boolean following = currentUser != null &&
                followRepository.existsByFollowerAndFollowed(currentUser, comment.getAuthor());

        ProfileResponse author = ProfileResponse.builder()
                .username(comment.getAuthor().getUsername())
                .bio(comment.getAuthor().getBio())
                .image(comment.getAuthor().getImage())
                .following(following)
                .build();

        return SingleCommentResponse.Comment.builder()
                .id(comment.getId())
                .body(comment.getBody())
                .createdAt(comment.getCreatedAt().format(ISO_FORMAT))
                .updatedAt(comment.getUpdatedAt().format(ISO_FORMAT))
                .author(author)
                .build();
    }
}
