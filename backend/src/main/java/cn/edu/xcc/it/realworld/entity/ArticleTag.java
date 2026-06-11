package cn.edu.xcc.it.realworld.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "article_tags", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"article_id", "tag_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleTag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tag_id", nullable = false)
    private Tag tag;
}
