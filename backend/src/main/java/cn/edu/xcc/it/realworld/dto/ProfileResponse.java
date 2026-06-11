package cn.edu.xcc.it.realworld.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileResponse {
    private String username;
    private String bio;
    private String image;
    private boolean following;

    public static ProfileResponse fromUser(cn.edu.xcc.it.realworld.entity.User user, boolean following) {
        return ProfileResponse.builder()
                .username(user.getUsername())
                .bio(user.getBio())
                .image(user.getImage())
                .following(following)
                .build();
    }
}
