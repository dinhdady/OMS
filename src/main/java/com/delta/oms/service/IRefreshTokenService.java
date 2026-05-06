package com.delta.oms.service;

import com.delta.oms.entity.RefreshToken;
import com.delta.oms.entity.User;

/**
 * Interface for Refresh Token Service
 * Manages refresh token lifecycle for authentication
 */
public interface IRefreshTokenService {

    /**
     * Creates new refresh token for user
     *
     * @param user User entity
     * @return Created refresh token
     */
    RefreshToken createRefreshToken(User user);

    /**
     * Finds non-revoked refresh token by token string
     *
     * @param token Token string
     * @return Refresh token entity
     * @throws BusinessException if token invalid or revoked
     */
    RefreshToken findByToken(String token);

    /**
     * Verifies token hasn't expired
     *
     * @param token Refresh token
     * @return Token if valid
     * @throws BusinessException if expired
     */
    RefreshToken verifyExpiration(RefreshToken token);

    /**
     * Revokes (invalidates) a refresh token
     *
     * @param token Token to revoke
     */
    void revokeToken(RefreshToken token);

    /**
     * Revokes all refresh tokens for a user
     * Used for logout from all devices
     *
     * @param user User entity
     */
    void revokeAllUserTokens(User user);

    /**
     * Deletes expired tokens from database
     * Scheduled cleanup job
     */
    void deleteExpiredTokens();
}