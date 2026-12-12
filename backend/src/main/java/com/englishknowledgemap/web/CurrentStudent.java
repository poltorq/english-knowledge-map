package com.englishknowledgemap.web;

import com.englishknowledgemap.error.ApiException;
import java.security.Principal;
import org.springframework.http.HttpStatus;

public final class CurrentStudent {

    private CurrentStudent() {}

    public static String required(Principal principal) {
        if (principal == null || principal.getName().isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Authentication is required");
        }
        return principal.getName();
    }
}
