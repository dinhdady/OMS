package com.delta.oms.common.validation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
@Slf4j
public class PasswordValidator {

    private static final Pattern PASSWORD_PATTERN = 
        Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$");

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 128;

    public boolean isValid(String password) {
        if (password == null) {
            log.warn("Password validation failed: null password");
            return false;
        }

        if (password.length() < MIN_LENGTH) {
            log.warn("Password validation failed: too short ({} chars)", password.length());
            return false;
        }

        if (password.length() > MAX_LENGTH) {
            log.warn("Password validation failed: too long ({} chars)", password.length());
            return false;
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            log.warn("Password validation failed: does not meet complexity requirements");
            return false;
        }

        return true;
    }

    public String getValidationMessage() {
        return String.format(
            "Password must be between %d and %d characters long, contain at least one digit, " +
            "one lowercase letter, one uppercase letter, and one special character (@#$%^&+=!)",
            MIN_LENGTH, MAX_LENGTH
        );
    }

    public String generateSecurePassword() {
        // This is for testing purposes only
        // In production, use a proper password generation library
        return "SecurePass123!";
    }
}
