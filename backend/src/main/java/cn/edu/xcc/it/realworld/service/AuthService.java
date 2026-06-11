package cn.edu.xcc.it.realworld.service;

import cn.edu.xcc.it.realworld.config.JwtUtils;
import cn.edu.xcc.it.realworld.dto.RegisterRequest;
import cn.edu.xcc.it.realworld.dto.UserResponse;
import cn.edu.xcc.it.realworld.entity.User;
import cn.edu.xcc.it.realworld.exception.ConflictException;
import cn.edu.xcc.it.realworld.exception.UnauthorizedException;
import cn.edu.xcc.it.realworld.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Transactional
    public UserResponse register(RegisterRequest.User request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("email", "has already been taken");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("username", "has already been taken");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        user = userRepository.save(user);

        String token = jwtUtils.generateToken(user.getUsername());
        return UserResponse.fromUser(user, token);
    }

    public UserResponse login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("email or password is invalid"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("email or password is invalid");
        }

        String token = jwtUtils.generateToken(user.getUsername());
        return UserResponse.fromUser(user, token);
    }
}
