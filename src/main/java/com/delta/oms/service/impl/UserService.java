package com.delta.oms.service.impl;

import com.delta.oms.entity.User;
import com.delta.oms.common.exception.BusinessException;
import com.delta.oms.common.exception.DuplicateResourceException;
import com.delta.oms.common.exception.ResourceNotFoundException;
import com.delta.oms.common.enums.UserStatus;
import com.delta.oms.dto.UserCreateDto;
import com.delta.oms.dto.UserDto;
import com.delta.oms.dto.UserUpdateDto;
import com.delta.oms.entity.Role;
import com.delta.oms.repository.RoleRepository;
import com.delta.oms.repository.UserRepository;
import com.delta.oms.service.IUserService;
import com.delta.oms.common.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService implements IUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public UserDto createUser(UserCreateDto userCreateDto) {
        log.info("Creating user with username: {}", userCreateDto.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(userCreateDto.getUsername())) {
            throw new DuplicateResourceException("User", "username", userCreateDto.getUsername());
        }

        // Check if email already exists
        if (userRepository.existsByEmail(userCreateDto.getEmail())) {
            throw new DuplicateResourceException("User", "email", userCreateDto.getEmail());
        }

        // Get roles
        List<Role> roles = roleRepository.findAllById(userCreateDto.getRoleIds());
        if (roles.isEmpty()) {
            throw new BusinessException("At least one valid role is required");
        }

        // Create user
        User user = new User();
        user.setUsername(userCreateDto.getUsername());
        user.setEmail(userCreateDto.getEmail());
        user.setPasswordHash(passwordEncoder.encode(userCreateDto.getPassword()));
        user.setFullName(userCreateDto.getFullName());
        user.setPhone(userCreateDto.getPhone());
        user.setAvatarUrl(userCreateDto.getAvatarUrl());
        user.setStatus(userCreateDto.getStatus());
        user.setRoles(roles);
        user.setRole(resolvePrimaryRole(roles));

        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());

        return convertToDto(savedUser);
    }
    @Override
    public UserDto updateUser(Long id, UserUpdateDto userUpdateDto) {
        log.info("Updating user with ID: {}", id);

        User user = userRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        // Check email uniqueness if email is being updated
        if (userUpdateDto.getEmail() != null && !userUpdateDto.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(userUpdateDto.getEmail())) {
                throw new DuplicateResourceException("User", "email", userUpdateDto.getEmail());
            }
            user.setEmail(userUpdateDto.getEmail());
        }

        // Update fields
        if (userUpdateDto.getFullName() != null) {
            user.setFullName(userUpdateDto.getFullName());
        }
        if (userUpdateDto.getPhone() != null) {
            user.setPhone(userUpdateDto.getPhone());
        }
        if (userUpdateDto.getAvatarUrl() != null) {
            user.setAvatarUrl(userUpdateDto.getAvatarUrl());
        }
        if (userUpdateDto.getStatus() != null) {
            user.setStatus(userUpdateDto.getStatus());
        }

        // Update password if provided
        if (userUpdateDto.getPassword() != null && !userUpdateDto.getPassword().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(userUpdateDto.getPassword()));
        }

        // Update roles if provided
        if (userUpdateDto.getRoleIds() != null) {
            List<Role> roles = roleRepository.findAllById(userUpdateDto.getRoleIds());
            if (!roles.isEmpty()) {
                user.setRoles(roles);
                user.setRole(resolvePrimaryRole(roles));
            }
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with ID: {}", updatedUser.getId());

        return convertToDto(updatedUser);
    }
    @Override
    public UserDto getUserById(Long id) {
        User user = userRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return convertToDto(user);
    }
    @Override
    public UserDto getUserByUsername(String username) {
        User user = userRepository.findActiveByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return convertToDto(user);
    }
    @Override
    public Page<UserDto> getAllUsers(Pageable pageable, String search) {
        Page<User> users;
        if (search != null && !search.trim().isEmpty()) {
            users = userRepository.findActiveUsersWithSearch(search.trim(), pageable);
        } else {
            users = userRepository.findAllActive(pageable);
        }
        return users.map(this::convertToDto);
    }
    @Override
    public List<UserDto> getUsersByStatus(UserStatus status) {
        List<User> users = userRepository.findByStatus(status);
        return users.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    @Override
    public void deleteUser(Long id) {
        log.info("Soft deleting user with ID: {}", id);

        User user = userRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("User soft deleted successfully with ID: {}", id);
    }
    @Override
    public void updateUserLastLogin(Long userId) {
        User user = userRepository.findActiveById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
    }
    @Override
    public void lockUser(Long id) {
        User user = userRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        
        user.setStatus(UserStatus.LOCKED);
        userRepository.save(user);
        
        log.info("User locked successfully with ID: {}", id);
    }
    @Override
    public void unlockUser(Long id) {
        User user = userRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        
        log.info("User unlocked successfully with ID: {}", id);
    }

    public boolean isCurrentUser(Long id) {
        return userRepository.findActiveById(id)
                .map(User::getUsername)
                .map(SecurityUtils::isCurrentUser)
                .orElse(false);
    }

    private com.delta.oms.common.enums.UserRole resolvePrimaryRole(List<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return com.delta.oms.common.enums.UserRole.STAFF;
        }

        for (Role role : roles) {
            if (role == null || role.getName() == null || role.getName().isBlank()) {
                continue;
            }
            try {
                return com.delta.oms.common.enums.UserRole.valueOf(role.getName().trim().toUpperCase());
            } catch (IllegalArgumentException ignored) {
                // Ignore non-enum role names and continue searching for a compatible primary role.
            }
        }

        return com.delta.oms.common.enums.UserRole.STAFF;
    }

    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhone(user.getPhone());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setStatus(user.getStatus());
        dto.setRoles(user.getRoles().stream().map(Role::getName).collect(Collectors.toList()));
        dto.setLastLoginAt(user.getLastLoginAt());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        dto.setCreatedBy(user.getCreatedBy());
        dto.setUpdatedBy(user.getUpdatedBy());
        return dto;
    }
}
