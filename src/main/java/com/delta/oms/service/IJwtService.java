package com.delta.oms.service;

import io.jsonwebtoken.Claims;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

/**
 * Interface for JWT Service
 * Handles JWT token generation, validation, and extraction
 */
public interface IJwtService {

    /**
     * Extracts username from JWT token
     *
     * @param token JWT token
     * @return Username from token
     */
    String extractUsername(String token);

    /**
     * Extracts expiration date from token
     *
     * @param token JWT token
     * @return Expiration date
     */
    Date extractExpiration(String token);

    /**
     * Extracts specific claim from token
     *
     * @param token JWT token
     * @param claimsResolver Function to extract claim
     * @return Extracted claim value
     */
    <T> T extractClaim(String token, Function<Claims, T> claimsResolver);

    /**
     * Generates token with default claims
     *
     * @param userDetails User details
     * @return Generated JWT token
     */
    String generateToken(UserDetails userDetails);

    /**
     * Generates token with additional claims
     *
     * @param extraClaims Additional claims to include
     * @param userDetails User details
     * @return Generated JWT token
     */
    String generateToken(Map<String, Object> extraClaims, UserDetails userDetails);

    /**
     * Validates token against user details
     *
     * @param token JWT token
     * @param userDetails User details to validate against
     * @return True if token is valid
     */
    Boolean validateToken(String token, UserDetails userDetails);

    /**
     * Extracts expiration as LocalDateTime
     *
     * @param token JWT token
     * @return Expiration as LocalDateTime
     */
    LocalDateTime extractExpirationAsLocalDateTime(String token);
}