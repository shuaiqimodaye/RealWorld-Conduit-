package cn.edu.xcc.it.realworld.service;

import cn.edu.xcc.it.realworld.dto.ProfileResponse;
import cn.edu.xcc.it.realworld.entity.Follow;
import cn.edu.xcc.it.realworld.entity.User;
import cn.edu.xcc.it.realworld.exception.NotFoundException;
import cn.edu.xcc.it.realworld.repository.FollowRepository;
import cn.edu.xcc.it.realworld.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final FollowRepository followRepository;

    public ProfileResponse getProfile(String username, User currentUser) {
        User target = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("username", "not found"));

        boolean following = currentUser != null &&
                followRepository.existsByFollowerAndFollowed(currentUser, target);

        return ProfileResponse.fromUser(target, following);
    }

    @Transactional
    public ProfileResponse followUser(String username, User currentUser) {
        User target = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("username", "not found"));

        if (!followRepository.existsByFollowerAndFollowed(currentUser, target)) {
            Follow follow = Follow.builder()
                    .follower(currentUser)
                    .followed(target)
                    .build();
            followRepository.save(follow);
        }

        return ProfileResponse.fromUser(target, true);
    }

    @Transactional
    public ProfileResponse unfollowUser(String username, User currentUser) {
        User target = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("username", "not found"));

        followRepository.findByFollowerAndFollowed(currentUser, target)
                .ifPresent(followRepository::delete);

        return ProfileResponse.fromUser(target, false);
    }
}
