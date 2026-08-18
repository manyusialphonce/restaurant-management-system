package com.restaurant.management.security;

import org.springframework.security.core.context.SecurityContextHolder;

/** Small helper to read the currently authenticated principal's username. */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static String getCurrentUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetailsImpl userDetails) {
            return userDetails.getUsername();
        }
        return principal.toString();
    }
}
