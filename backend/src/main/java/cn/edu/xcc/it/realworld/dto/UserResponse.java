package cn.edu.xcc.it.realworld.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private String email;
    private String token;
    private String username;
    private String bio;
    private String image;

    public static UserResponse fromUser(cn.edu.xcc.it.realworld.entity.User user, String token) {
        return UserResponse.builder()
                .email(user.getEmail())
                .username(user.getUsername())
                .bio(user.getBio())
                .image(user.getImage())
                .token(token)
                .build();
    }
}
