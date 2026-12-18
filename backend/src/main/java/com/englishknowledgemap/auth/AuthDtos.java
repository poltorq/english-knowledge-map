package com.englishknowledgemap.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record Credentials(
            @NotBlank @Email @Size(max = 320) String email,
            @NotBlank @Size(max = 72) String password) {
        public Credentials {
            if (email != null) email = email.strip();
        }
    }
    public record Registration(
            @NotBlank @Email @Size(max = 320) String email,
            @NotBlank @Size(max = 72) String password,
            @Pattern(regexp = "STUDENT|TEACHER") String role) {
        public Registration {
            if (email != null) email = email.strip();
        }
    }

    public record Account(long id, String email, User.Role role) {
        static Account from(User user) {
            return new Account(user.getId(), user.getEmail(), user.getRole());
        }
    }
}
