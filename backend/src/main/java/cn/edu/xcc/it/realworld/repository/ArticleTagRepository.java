package cn.edu.xcc.it.realworld.repository;

import cn.edu.xcc.it.realworld.entity.Article;
import cn.edu.xcc.it.realworld.entity.ArticleTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleTagRepository extends JpaRepository<ArticleTag, Long> {
    List<ArticleTag> findByArticle(Article article);
    void deleteByArticle(Article article);
}
