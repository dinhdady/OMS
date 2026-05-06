package com.delta.oms.service;

import com.delta.oms.dto.request.LoginRequest;
import com.delta.oms.dto.request.RefreshTokenRequest;
import com.delta.oms.dto.response.LoginResponse;
import com.delta.oms.entity.User;

/**
 * Interface for Authentication Service
 * Handles user authentication, token management, and logout operations
 */
public interface IAuthService {

    /**
     * Authenticates user and generates access/refresh tokens
     * Updates user's last login timestamp
     *
     * @param request Login credentials
     * @return LoginResponse with tokens and user info
     * @throws BusinessException if credentials are invalid
     */
    LoginResponse login(LoginRequest request);

    /**
     * Refreshes access token using valid refresh token
     * Revokes old refresh token and creates new one
     *
     * @param request Refresh token request
     * @return New LoginResponse with fresh tokens
     * @throws BusinessException if refresh token is invalid or expired
     */
    LoginResponse refreshToken(RefreshTokenRequest request);

    /**
     * Logs out user by revoking refresh token
     *
     * @param refreshToken Token to revoke
     */
    void logout(String refreshToken);

    /**
     * Logs out user from all devices by revoking all refresh tokens
     *
     * @param username Username of user to logout from all devices
     * @throws ResourceNotFoundException if user not found
     */
    void logoutAllDevices(String username);

    /**
     * Creates default admin user if not exists
     *
     * @return Created or existing admin user
     */
    User createDefaultAdmin();
}