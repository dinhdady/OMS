package com.delta.oms.common.validation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
@Slf4j
public class EmailValidator {

    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final int MAX_LENGTH = 254;

    public boolean isValid(String email) {
        if (email == null) {
            log.warn("Email validation failed: null email");
            return false;
        }

        if (email.length() > MAX_LENGTH) {
            log.warn("Email validation failed: too long ({} chars)", email.length());
            return false;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            log.warn("Email validation failed: invalid format for {}", email);
            return false;
        }

        return true;
    }

    public String getValidationMessage() {
        return "Email must be a valid email address format and not exceed " + MAX_LENGTH + " characters";
    }

    public boolean isBusinessEmail(String email) {
        if (!isValid(email)) {
            return false;
        }

        String[] businessDomains = {
            "gmail.com", "yahoo.com", "hotmail.com", "outlook.com", 
            "aol.com", "icloud.com", "mail.com"
        };

        String domain = email.substring(email.lastIndexOf("@") + 1).toLowerCase();
        
        for (String businessDomain : businessDomains) {
            if (domain.equals(businessDomain)) {
                return true;
            }
        }

        return false;
    }
}
