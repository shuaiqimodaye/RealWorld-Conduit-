package cn.edu.xcc.it.realworld.controller;

import cn.edu.xcc.it.realworld.dto.ProfileResponse;
import cn.edu.xcc.it.realworld.entity.User;
import cn.edu.xcc.it.realworld.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/{username}")
    public ResponseEntity<Map<String, ProfileResponse>> getProfile(
            @PathVariable String username,
            @AuthenticationPrincipal User currentUser) {
        ProfileResponse profile = profileService.getProfile(username, currentUser);
        return ResponseEntity.ok(Map.of("profile", profile));
    }

    @PostMapping("/{username}/follow")
    public ResponseEntity<Map<String, ProfileResponse>> followUser(
            @PathVariable String username,
            @AuthenticationPrincipal User currentUser) {
        ProfileResponse profile = profileService.followUser(username, currentUser);
        return ResponseEntity.ok(Map.of("profile", profile));
    }

    @DeleteMapping("/{username}/follow")
    public ResponseEntity<Map<String, ProfileResponse>> unfollowUser(
            @PathVariable String username,
            @AuthenticationPrincipal User currentUser) {
        ProfileResponse profile = profileService.unfollowUser(username, currentUser);
        return ResponseEntity.ok(Map.of("profile", profile));
    }
}
