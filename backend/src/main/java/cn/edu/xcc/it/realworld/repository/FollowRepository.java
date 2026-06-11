package cn.edu.xcc.it.realworld.repository;

import cn.edu.xcc.it.realworld.entity.Follow;
import cn.edu.xcc.it.realworld.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {
    boolean existsByFollowerAndFollowed(User follower, User followed);
    Optional<Follow> findByFollowerAndFollowed(User follower, User followed);
    long countByFollowed(User followed);
}
