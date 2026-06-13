package cn.edu.xcc.it.realworld.controller;

import cn.edu.xcc.it.realworld.dto.LoginRequest;
import cn.edu.xcc.it.realworld.dto.RegisterRequest;
import cn.edu.xcc.it.realworld.dto.UpdateUserRequest;
import cn.edu.xcc.it.realworld.dto.UserResponse;
import cn.edu.xcc.it.realworld.entity.User;
import cn.edu.xcc.it.realworld.service.AuthService;
import cn.edu.xcc.it.realworld.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/users")
    public ResponseEntity<Map<String, UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = authService.register(request.getUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("user", response));
    }

    @PostMapping("/users/login")
    public ResponseEntity<Map<String, UserResponse>> login(@Valid @RequestBody LoginRequest request) {
        UserResponse response = authService.login(request.getUser().getEmail(), request.getUser().getPassword());
        return ResponseEntity.ok(Map.of("user", response));
    }

    @GetMapping("/user")
    public ResponseEntity<Map<String, UserResponse>> getCurrentUser(@AuthenticationPrincipal User user) {
        UserResponse response = userService.getCurrentUser(user.getUsername());
        return ResponseEntity.ok(Map.of("user", response));
    }

    @PutMapping("/user")
    public ResponseEntity<Map<String, UserResponse>> updateUser(@AuthenticationPrincipal User user,
                                                     @Valid @RequestBody UpdateUserRequest request) {
        UserResponse response = userService.updateUser(user.getUsername(), request.getUser());
        return ResponseEntity.ok(Map.of("user", response));
    }
}
