package com.arogya.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Utility class for extracting the currently authenticated user's email
 * from the Spring Security context.
 */
public class SecurityUtils {

    private SecurityUtils() {}

    /**
     * Returns the email (username) of the currently logged-in user.
     * Returns null if no user is authenticated.
     */
    public static String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        if (principal instanceof UserDetails ud) {
            return ud.getUsername();
        }
        return principal.toString();
    }
}
