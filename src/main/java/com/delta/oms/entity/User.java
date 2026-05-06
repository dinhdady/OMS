package com.delta.oms.entity;

import com.delta.oms.common.BaseEntity;
import com.delta.oms.common.enums.UserRole;
import com.delta.oms.common.enums.UserStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_username", columnList = "username"),
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_status", columnList = "status")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity implements UserDetails {

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @NotBlank
    @Basic(optional = false)
    @Column(name = "full_name", nullable = false, length = 200, columnDefinition = "VARCHAR(200) NOT NULL DEFAULT ''")
    private String fullName;

    @Column(length = 15)
    private String phone;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;

    // THÊM field enabled cho database
    @Builder.Default
    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private List<Role> roles = new ArrayList<>();

    @PrePersist
    @PreUpdate
    private void ensureFullName() {
        if (this.fullName == null || this.fullName.isBlank()) {
            this.fullName = this.username != null ? this.username : "Unknown User";
        }
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        this.password = passwordHash;
    }

    public String getPasswordHash() {
        return passwordHash != null ? passwordHash : password;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
        this.active = status == UserStatus.ACTIVE;
        this.enabled = status == UserStatus.ACTIVE;  // Đồng bộ enabled với status
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
        this.lastLogin = lastLoginAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt != null ? lastLoginAt : lastLogin;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();

        if (roles != null && !roles.isEmpty()) {
            roles.stream()
                    .map(Role::getName)
                    .filter(name -> name != null && !name.isBlank())
                    .map(name -> "ROLE_" + name.trim().toUpperCase(Locale.ROOT))
                    .map(SimpleGrantedAuthority::new)
                    .forEach(authorities::add);

            roles.stream()
                    .flatMap(role -> role.getPermissions().stream())
                    .map(permission -> new SimpleGrantedAuthority(permission.getName()))
                    .forEach(authorities::add);
        }

        if (authorities.isEmpty() && role != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
        }

        if (authorities.isEmpty()) {
            return Collections.emptyList();
        }

        return new ArrayList<>(authorities);
    }

    public String getPrimaryRoleName() {
        if (roles != null && !roles.isEmpty()) {
            for (Role assignedRole : roles) {
                if (assignedRole != null && assignedRole.getName() != null && !assignedRole.getName().isBlank()) {
                    return assignedRole.getName().trim().toUpperCase(Locale.ROOT);
                }
            }
        }
        return role != null ? role.name() : UserRole.STAFF.name();
    }

    @Override
    public String getPassword() {
        return password != null ? password : passwordHash;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return status != UserStatus.LOCKED && active && deletedAt == null;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled != null ? enabled : (status == UserStatus.ACTIVE && active && deletedAt == null);
    }
}
