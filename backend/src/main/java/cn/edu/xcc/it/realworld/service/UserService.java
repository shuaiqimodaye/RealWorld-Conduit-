package cn.edu.xcc.it.realworld.service;

import cn.edu.xcc.it.realworld.config.JwtUtils;
import cn.edu.xcc.it.realworld.dto.UpdateUserRequest;
import cn.edu.xcc.it.realworld.dto.UserResponse;
import cn.edu.xcc.it.realworld.entity.User;
import cn.edu.xcc.it.realworld.exception.ConflictException;
import cn.edu.xcc.it.realworld.exception.NotFoundException;
import cn.edu.xcc.it.realworld.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public UserResponse getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("user", "not found"));

        String token = jwtUtils.generateToken(user.getUsername());
        return UserResponse.fromUser(user, token);
    }

    @Transactional
    public UserResponse updateUser(String username, UpdateUserRequest.User request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("user", "not found"));

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new ConflictException("email", "has already been taken");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new ConflictException("username", "has already been taken");
            }
            user.setUsername(request.getUsername());
        }

        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }

        if (request.getImage() != null) {
            user.setImage(request.getImage());
        }

        user = userRepository.save(user);

        String token = jwtUtils.generateToken(user.getUsername());
        return UserResponse.fromUser(user, token);
    }
}
