package com.delta.oms.controller;

import com.delta.oms.dto.request.LoginRequest;
import com.delta.oms.dto.response.LoginResponse;
import com.delta.oms.dto.request.RefreshTokenRequest;
import com.delta.oms.service.IAuthService;
import com.delta.oms.service.impl.AuthService;
import com.delta.oms.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final IAuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Login attempt for user: {}", request.getUsername());
        
        LoginResponse response = authService.login(request);
        
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        
        log.info("Token refresh request");
        
        LoginResponse response = authService.refreshToken(request);
        
        return ResponseEntity.ok(ApiResponse.success(response, "Token refreshed successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Logout request");
        
        authService.logout(request.getRefreshToken());
        
        return ResponseEntity.ok(ApiResponse.success(null, "Logout successful"));
    }

    @PostMapping("/logout-all")
    public ResponseEntity<ApiResponse<Void>> logoutAllDevices(
            HttpServletRequest httpRequest) {
        
        // Get username from current authenticated user
        String username = httpRequest.getUserPrincipal().getName();
        
        log.info("Logout all devices request for user: {}", username);
        
        authService.logoutAllDevices(username);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Logged out from all devices"));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<LoginResponse.UserInfo>> getCurrentUser(
            HttpServletRequest httpRequest) {
        
        String username = httpRequest.getUserPrincipal().getName();
        
        // This would typically be implemented with a UserDetailsService
        // For now, return basic user info
        LoginResponse.UserInfo userInfo = LoginResponse.UserInfo.builder()
                .username(username)
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(userInfo, "Current user info retrieved"));
    }
}
