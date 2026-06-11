package cn.edu.xcc.it.realworld.repository;

import cn.edu.xcc.it.realworld.entity.Article;
import cn.edu.xcc.it.realworld.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    Optional<Article> findBySlug(String slug);
    boolean existsBySlug(String slug);

    List<Article> findByAuthorOrderByCreatedAtDesc(User author, Pageable pageable);

    @Query("SELECT a FROM Article a ORDER BY a.createdAt DESC")
    List<Article> findAllArticles(Pageable pageable);

    @Query("SELECT COUNT(a) FROM Article a")
    long countAllArticles();

    @Query("SELECT a FROM Article a WHERE a.author = :author ORDER BY a.createdAt DESC")
    List<Article> findByAuthor(@Param("author") User author, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Article a WHERE a.author = :author")
    long countByAuthor(@Param("author") User author);

    @Query("SELECT a FROM Article a JOIN a.tags at JOIN at.tag t WHERE t.name = :tag ORDER BY a.createdAt DESC")
    List<Article> findByTag(@Param("tag") String tag, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Article a JOIN a.tags at JOIN at.tag t WHERE t.name = :tag")
    long countByTag(@Param("tag") String tag);

    @Query("SELECT a FROM Article a JOIN Favorite f ON f.article = a WHERE f.user = :user ORDER BY a.createdAt DESC")
    List<Article> findFavoritedByUser(@Param("user") User user, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Article a JOIN Favorite f ON f.article = a WHERE f.user = :user")
    long countFavoritedByUser(@Param("user") User user);

    @Query("SELECT a FROM Article a WHERE a.author IN " +
           "(SELECT f.followed FROM Follow f WHERE f.follower = :user) ORDER BY a.createdAt DESC")
    List<Article> findFeedArticles(@Param("user") User user, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Article a WHERE a.author IN " +
           "(SELECT f.followed FROM Follow f WHERE f.follower = :user)")
    long countFeedArticles(@Param("user") User user);
}
