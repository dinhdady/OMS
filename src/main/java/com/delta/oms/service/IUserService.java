package com.delta.oms.service;

import com.delta.oms.common.enums.UserStatus;
import com.delta.oms.dto.UserCreateDto;
import com.delta.oms.dto.UserDto;
import com.delta.oms.dto.UserUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Interface for User Service
 * Manages system users, authentication data, and user state
 */
public interface IUserService {

    /**
     * Creates new system user
     * Encrypts password, validates username/email uniqueness
     *
     * @param userCreateDto User creation data
     * @return Created user DTO
     * @throws DuplicateResourceException if username or email exists
     * @throws BusinessException if no valid roles provided
     */
    UserDto createUser(UserCreateDto userCreateDto);

    /**
     * Updates existing user
     * Handles password encryption if changed
     *
     * @param id User ID
     * @param userUpdateDto Update data
     * @return Updated user DTO
     * @throws ResourceNotFoundException if user not found
     * @throws DuplicateResourceException if email already used by another user
     */
    UserDto updateUser(Long id, UserUpdateDto userUpdateDto);

    /**
     * Retrieves user by ID
     *
     * @param id User ID
     * @return User DTO
     * @throws ResourceNotFoundException if not found
     */
    UserDto getUserById(Long id);

    /**
     * Retrieves active user by username
     *
     * @param username Username
     * @return User DTO
     * @throws ResourceNotFoundException if not found or inactive
     */
    UserDto getUserByUsername(String username);

    /**
     * Gets paginated list of users with optional search
     *
     * @param pageable Pagination parameters
     * @param search Search keyword (optional)
     * @return Page of users
     */
    Page<UserDto> getAllUsers(Pageable pageable, String search);

    /**
     * Gets users by status
     *
     * @param status User status
     * @return List of users with given status
     */
    List<UserDto> getUsersByStatus(UserStatus status);

    /**
     * Soft deletes user
     *
     * @param id User ID
     * @throws ResourceNotFoundException if user not found
     */
    void deleteUser(Long id);

    /**
     * Updates user's last login timestamp
     *
     * @param userId User ID
     * @throws ResourceNotFoundException if user not found
     */
    void updateUserLastLogin(Long userId);

    /**
     * Locks user account (prevents login)
     *
     * @param id User ID
     * @throws ResourceNotFoundException if user not found
     */
    void lockUser(Long id);

    /**
     * Unlocks user account
     *
     * @param id User ID
     * @throws ResourceNotFoundException if user not found
     */
    void unlockUser(Long id);
}