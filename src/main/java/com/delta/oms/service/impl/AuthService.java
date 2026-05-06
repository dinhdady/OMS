package com.delta.oms.service.impl;

import com.delta.oms.dto.request.LoginRequest;
import com.delta.oms.dto.response.LoginResponse;
import com.delta.oms.dto.request.RefreshTokenRequest;
import com.delta.oms.entity.User;
import com.delta.oms.common.exception.BusinessException;
import com.delta.oms.common.exception.ResourceNotFoundException;
import com.delta.oms.entity.RefreshToken;
import com.delta.oms.repository.UserRepository;
import com.delta.oms.service.IAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;

    @Value("${app.jwt.expiration}")
    private Long jwtExpiration;

    @Transactional
    @Override
    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            User user = userRepository.findActiveByUsername(request.getUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "username", request.getUsername()));

            user.setLastLogin(java.time.LocalDateTime.now());
            userRepository.save(user);

            String accessToken = generateAccessToken(user);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .expiresIn(jwtExpiration)
                    .user(LoginResponse.UserInfo.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .email(user.getEmail())
                            .fullName(user.getFullName())
                            .role(user.getPrimaryRoleName())
                            .build())
                    .build();

        } catch (BadCredentialsException e) {
            throw new BusinessException("Invalid username or password");
        } catch (Exception e) {
            log.error("Login failed for user: {}", request.getUsername(), e);
            throw new BusinessException("Login failed: " + e.getMessage());
        }
    }
    @Transactional
    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        try {
            // Find refresh token
            RefreshToken refreshToken = refreshTokenService.findByToken(request.getRefreshToken());
            refreshToken = refreshTokenService.verifyExpiration(refreshToken);

            // Get user
            User user = refreshToken.getUser();
            if (!user.getActive()) {
                throw new BusinessException("User account is not active");
            }

            // Revoke old refresh token
            refreshTokenService.revokeToken(refreshToken);

            // Generate new tokens
            String accessToken = generateAccessToken(user);
            RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user);

            // Build response
            return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(newRefreshToken.getToken())
                .expiresIn(jwtExpiration)
                .user(LoginResponse.UserInfo.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .role(user.getPrimaryRoleName())
                    .build())
                .build();

        } catch (ResourceNotFoundException e) {
            throw new BusinessException("Invalid refresh token");
        } catch (RuntimeException e) {
            throw new BusinessException("Refresh token expired or invalid");
        }
    }

    @Transactional
    @Override
    public void logout(String refreshToken) {
        try {
            RefreshToken token = refreshTokenService.findByToken(refreshToken);
            refreshTokenService.revokeToken(token);
            log.info("User logged out successfully");
        } catch (ResourceNotFoundException e) {
            log.warn("Refresh token not found during logout: {}", refreshToken);
            // Don't throw exception for logout - just log it
        }
    }

    @Transactional
    @Override
    public void logoutAllDevices(String username) {
        User user = userRepository.findActiveByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        refreshTokenService.revokeAllUserTokens(user);
        log.info("User {} logged out from all devices", username);
    }

    private String generateAccessToken(User user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getPrimaryRoleName());
        claims.put("userId", user.getId());

        return jwtService.generateToken(claims, userDetails);
    }

    @Transactional
    @Override
    public User createDefaultAdmin() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                .username("admin")
                .email("admin@deltaoms.com")
                .password(passwordEncoder.encode("admin123"))
                .fullName("System Administrator")
                .role(com.delta.oms.common.enums.UserRole.ADMIN)
                .active(true)
                .build();

            admin = userRepository.save(admin);
            log.info("Default admin user created: admin/admin123");
            return admin;
        }
        return userRepository.findByUsername("admin").orElse(null);
    }
}
