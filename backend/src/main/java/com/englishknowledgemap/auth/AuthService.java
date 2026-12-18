package com.englishknowledgemap.auth;

import com.englishknowledgemap.error.ApiException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public User register(AuthDtos.Registration request) {
        String password = request.password();
        if (password.length() < 8 || exceedsBcryptLimit(password)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PASSWORD",
                    "Password must contain at least 8 characters and at most 72 UTF-8 bytes");
        }
        String email = request.email().toLowerCase(Locale.ROOT);
        User.Role role = request.role() == null ? User.Role.STUDENT : User.Role.valueOf(request.role());
        try {
            return users.saveAndFlush(User.create(email, passwordEncoder.encode(password), role));
        } catch (DataIntegrityViolationException exception) {
            throw new ApiException(HttpStatus.CONFLICT, "REGISTRATION_FAILED",
                    "Unable to register with those details");
        }
    }

    @Transactional(readOnly = true)
    public User login(AuthDtos.Credentials request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (exceedsBcryptLimit(request.password())) {
            throw invalidCredentials();
        }
        try {
            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
        } catch (BadCredentialsException exception) {
            throw invalidCredentials();
        }
        return users.findByEmail(email).orElseThrow(AuthService::invalidCredentials);
    }

    private static boolean exceedsBcryptLimit(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > 72;
    }

    private static ApiException invalidCredentials() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password");
    }
}
