package cn.edu.xcc.it.realworld.repository;

import cn.edu.xcc.it.realworld.entity.Article;
import cn.edu.xcc.it.realworld.entity.Favorite;
import cn.edu.xcc.it.realworld.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    boolean existsByUserAndArticle(User user, Article article);
    Optional<Favorite> findByUserAndArticle(User user, Article article);
    long countByArticle(Article article);
}
