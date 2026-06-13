package cn.edu.xcc.it.realworld.service;

import cn.edu.xcc.it.realworld.dto.ProfileResponse;
import cn.edu.xcc.it.realworld.dto.SingleArticleResponse;
import cn.edu.xcc.it.realworld.dto.MultipleArticlesResponse;
import cn.edu.xcc.it.realworld.entity.*;
import cn.edu.xcc.it.realworld.exception.ForbiddenException;
import cn.edu.xcc.it.realworld.exception.NotFoundException;
import cn.edu.xcc.it.realworld.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final TagRepository tagRepository;
    private final FavoriteRepository favoriteRepository;
    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final ArticleTagRepository articleTagRepository;

    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

    @Transactional
    public SingleArticleResponse createArticle(String title, String description, String body,
                                                List<String> tagList, User author) {
        String slug = generateSlug(title);

        Article article = Article.builder()
                .slug(slug)
                .title(title)
                .description(description)
                .body(body)
                .author(author)
                .build();

        article = articleRepository.save(article);

        if (tagList != null) {
            for (String tagName : tagList) {
                Tag tag = tagRepository.findByName(tagName)
                        .orElseGet(() -> tagRepository.save(Tag.builder().name(tagName).build()));
                articleTagRepository.save(ArticleTag.builder().article(article).tag(tag).build());
            }
        }

        return toSingleArticleResponse(article, author, false);
    }

    public SingleArticleResponse getArticle(String slug, User currentUser) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("article", "not found"));

        boolean favorited = currentUser != null &&
                favoriteRepository.existsByUserAndArticle(currentUser, article);

        return toSingleArticleResponse(article, currentUser, favorited);
    }

    public MultipleArticlesResponse listArticles(String tag, String author, String favoritedBy,
                                                  int limit, int offset, User currentUser) {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        List<Article> articles;
        long total;

        var pageable = PageRequest.of(offset / limit, limit,
                Sort.by(Sort.Direction.DESC, "createdAt"));

        if (tag != null) {
            articles = articleRepository.findByTag(tag, pageable);
            total = articleRepository.countByTag(tag);
        } else if (author != null) {
            User authorUser = userRepository.findByUsername(author).orElse(null);
            if (authorUser == null) {
                return new MultipleArticlesResponse(List.of(), 0);
            }
            articles = articleRepository.findByAuthor(authorUser, pageable);
            total = articleRepository.countByAuthor(authorUser);
        } else if (favoritedBy != null) {
            User favUser = userRepository.findByUsername(favoritedBy).orElse(null);
            if (favUser == null) {
                return new MultipleArticlesResponse(List.of(), 0);
            }
            articles = articleRepository.findFavoritedByUser(favUser, pageable);
            total = articleRepository.countFavoritedByUser(favUser);
        } else {
            articles = articleRepository.findAllArticles(pageable);
            total = articleRepository.countAllArticles();
        }

        List<SingleArticleResponse.Article> articleList = articles.stream()
                .map(a -> {
                    boolean fav = currentUser != null &&
                            favoriteRepository.existsByUserAndArticle(currentUser, a);
                    return toArticleItem(a, currentUser, fav);
                })
                .collect(Collectors.toList());

        return MultipleArticlesResponse.builder()
                .articles(articleList)
                .articlesCount((int) total)
                .build();
    }

    @Transactional
    public SingleArticleResponse updateArticle(String slug, String title, String description,
                                                String body, List<String> tagList, User currentUser) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("article", "not found"));

        if (!article.getAuthor().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("only the author can edit this article");
        }

        if (title != null) {
            article.setTitle(title);
            article.setSlug(generateSlug(title));
        }
        if (description != null) {
            article.setDescription(description);
        }
        if (body != null) {
            article.setBody(body);
        }

        if (tagList != null) {
            articleTagRepository.deleteByArticle(article);
            for (String tagName : tagList) {
                Tag tag = tagRepository.findByName(tagName)
                        .orElseGet(() -> tagRepository.save(Tag.builder().name(tagName).build()));
                articleTagRepository.save(ArticleTag.builder().article(article).tag(tag).build());
            }
        }

        article = articleRepository.save(article);
        boolean favorited = favoriteRepository.existsByUserAndArticle(currentUser, article);
        return toSingleArticleResponse(article, currentUser, favorited);
    }

    @Transactional
    public void deleteArticle(String slug, User currentUser) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("article", "not found"));

        if (!article.getAuthor().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("only the author can delete this article");
        }

        articleRepository.delete(article);
    }

    public MultipleArticlesResponse feedArticles(int limit, int offset, User currentUser) {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        var pageable = PageRequest.of(offset / limit, limit,
                Sort.by(Sort.Direction.DESC, "createdAt"));

        List<Article> articles = articleRepository.findFeedArticles(currentUser, pageable);
        long total = articleRepository.countFeedArticles(currentUser);

        List<SingleArticleResponse.Article> articleList = articles.stream()
                .map(a -> {
                    boolean fav = favoriteRepository.existsByUserAndArticle(currentUser, a);
                    return toArticleItem(a, currentUser, fav);
                })
                .collect(Collectors.toList());

        return MultipleArticlesResponse.builder()
                .articles(articleList)
                .articlesCount((int) total)
                .build();
    }

    @Transactional
    public SingleArticleResponse favoriteArticle(String slug, User currentUser) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("article", "not found"));

        if (!favoriteRepository.existsByUserAndArticle(currentUser, article)) {
            favoriteRepository.save(Favorite.builder().user(currentUser).article(article).build());
        }

        return toSingleArticleResponse(article, currentUser, true);
    }

    @Transactional
    public SingleArticleResponse unfavoriteArticle(String slug, User currentUser) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("article", "not found"));

        favoriteRepository.findByUserAndArticle(currentUser, article)
                .ifPresent(favoriteRepository::delete);

        return toSingleArticleResponse(article, currentUser, false);
    }

    private SingleArticleResponse toSingleArticleResponse(Article article, User currentUser, boolean favorited) {
        boolean following = currentUser != null &&
                followRepository.existsByFollowerAndFollowed(currentUser, article.getAuthor());

        ProfileResponse author = ProfileResponse.builder()
                .username(article.getAuthor().getUsername())
                .bio(article.getAuthor().getBio())
                .image(article.getAuthor().getImage())
                .following(following)
                .build();

        List<String> tagList = articleTagRepository.findByArticle(article).stream()
                .map(at -> at.getTag().getName())
                .collect(Collectors.toList());

        SingleArticleResponse.Article articleItem = SingleArticleResponse.Article.builder()
                .slug(article.getSlug())
                .title(article.getTitle())
                .description(article.getDescription())
                .body(article.getBody())
                .tagList(tagList)
                .createdAt(article.getCreatedAt().format(ISO_FORMAT))
                .updatedAt(article.getUpdatedAt().format(ISO_FORMAT))
                .favorited(favorited)
                .favoritesCount((int) favoriteRepository.countByArticle(article))
                .author(author)
                .build();

        return SingleArticleResponse.builder().article(articleItem).build();
    }

    private SingleArticleResponse.Article toArticleItem(Article article, User currentUser, boolean favorited) {
        boolean following = currentUser != null &&
                followRepository.existsByFollowerAndFollowed(currentUser, article.getAuthor());

        ProfileResponse author = ProfileResponse.builder()
                .username(article.getAuthor().getUsername())
                .bio(article.getAuthor().getBio())
                .image(article.getAuthor().getImage())
                .following(following)
                .build();

        List<String> tagList = articleTagRepository.findByArticle(article).stream()
                .map(at -> at.getTag().getName())
                .collect(Collectors.toList());

        return SingleArticleResponse.Article.builder()
                .slug(article.getSlug())
                .title(article.getTitle())
                .description(article.getDescription())
                .body(article.getBody())
                .tagList(tagList)
                .createdAt(article.getCreatedAt().format(ISO_FORMAT))
                .updatedAt(article.getUpdatedAt().format(ISO_FORMAT))
                .favorited(favorited)
                .favoritesCount((int) favoriteRepository.countByArticle(article))
                .author(author)
                .build();
    }

    private String generateSlug(String title) {
        String base = title.toLowerCase()
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("^-+|-+$", "");
        String slug = base;
        while (articleRepository.existsBySlug(slug)) {
            slug = base + "-" + UUID.randomUUID().toString().substring(0, 8);
        }
        return slug;
    }
}
