package cn.edu.xcc.it.realworld.repository;

import cn.edu.xcc.it.realworld.entity.Article;
import cn.edu.xcc.it.realworld.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByArticleOrderByCreatedAtDesc(Article article);
}
