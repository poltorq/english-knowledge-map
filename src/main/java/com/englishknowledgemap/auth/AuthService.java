package com.englishknowledgemap.auth;

import com.englishknowledgemap.error.ApiException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(AuthDtos.Credentials request) {
        String password = request.password();
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PASSWORD",
                    "Password must contain at least 8 characters and at most 72 UTF-8 bytes");
        }
        String email = request.email().toLowerCase(Locale.ROOT);
        try {
            return users.saveAndFlush(User.student(email, passwordEncoder.encode(password)));
        } catch (DataIntegrityViolationException exception) {
            throw new ApiException(HttpStatus.CONFLICT, "REGISTRATION_FAILED",
                    "Unable to register with those details");
        }
    }
}
