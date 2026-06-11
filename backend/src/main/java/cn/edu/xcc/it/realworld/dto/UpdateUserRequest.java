package cn.edu.xcc.it.realworld.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {
    @Data
    public static class User {
        @Email(message = "Invalid email format")
        private String email;

        @Size(min = 8, message = "Password must be at least 8 characters")
        private String password;

        @Size(min = 1, max = 50, message = "Username must be between 1 and 50 characters")
        private String username;

        private String bio;

        @Size(max = 500, message = "Image URL must be less than 500 characters")
        private String image;
    }

    private User user;
}
