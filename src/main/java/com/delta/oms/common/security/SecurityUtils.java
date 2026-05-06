package com.delta.oms.common.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Slf4j
public class SecurityUtils {

    public static Optional<String> getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        
        if (principal instanceof UserDetails) {
            return Optional.of(((UserDetails) principal).getUsername());
        } else if (principal instanceof String) {
            return Optional.of((String) principal);
        }
        
        return Optional.empty();
    }

    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }

    public static boolean hasAnyRole(String... roles) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> {
                    String authorityStr = authority.getAuthority();
                    for (String role : roles) {
                        if (authorityStr.equals("ROLE_" + role)) {
                            return true;
                        }
                    }
                    return false;
                });
    }

    public static boolean isCurrentUser(String username) {
        Optional<String> currentUsername = getCurrentUsername();
        return currentUsername.isPresent() && currentUsername.get().equals(username);
    }

    public static void logSecurityEvent(String event, String details) {
        Optional<String> username = getCurrentUsername();
        String user = username.orElse("anonymous");
        log.info("Security Event - User: {}, Event: {}, Details: {}", user, event, details);
    }

    public static String maskSensitiveData(String data) {
        if (data == null || data.length() <= 4) {
            return "****";
        }
        
        return data.substring(0, 2) + "****" + data.substring(data.length() - 2);
    }

    public static boolean isValidPasswordResetToken(String token) {
        // Basic validation - in production, implement proper token validation
        return token != null && token.length() >= 32 && token.matches("[a-zA-Z0-9-]+");
    }

    public static String generateSecureToken() {
        // Generate a secure random token
        // In production, use a proper cryptographic random generator
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }
}
