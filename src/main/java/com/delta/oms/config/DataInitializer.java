package com.delta.oms.config;

import com.delta.oms.common.enums.UserRole;
import com.delta.oms.common.enums.UserStatus;
import com.delta.oms.entity.Role;
import com.delta.oms.entity.User;
import com.delta.oms.repository.RoleRepository;
import com.delta.oms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Role adminRole = ensureRoleExists("ADMIN", "System administration");
        Role salesRole = ensureRoleExists("SALES", "Order and customer operations");
        ensureRoleExists("INVENTORY_MANAGER", "Inventory and warehouse operations");
        Role staffRole = ensureRoleExists("STAFF", "General staff access");

        if (userRepository.count() == 0) {
            log.info("Initializing default users...");

            String encodedPassword = passwordEncoder.encode("admin123");

            // Create admin user
            User admin = User.builder()
                    .username("admin")
                    .email("admin@delta.com")
                    .password(encodedPassword)
                    .passwordHash(encodedPassword)
                    .fullName("Admin User")
                    .role(UserRole.ADMIN)
                    .status(UserStatus.ACTIVE)
                    .active(true)
                    .enabled(true)  // THÊM: set enabled = true
                    .roles(List.of(adminRole))
                    .build();

            userRepository.save(admin);
            log.info("Created admin user: admin / admin123");

            // Create staff user
            User staff = User.builder()
                    .username("staff")
                    .email("staff@delta.com")
                    .password(encodedPassword)
                    .passwordHash(encodedPassword)
                    .fullName("Staff User")
                    .role(UserRole.STAFF)
                    .status(UserStatus.ACTIVE)
                    .active(true)
                    .enabled(true)  // THÊM: set enabled = true
                    .roles(List.of(salesRole != null ? salesRole : staffRole))
                    .build();

            userRepository.save(staff);
            log.info("Created staff user: staff / staff123");

            log.info("Data initialization completed!");
        } else {
            log.info("Users already exist, skipping initialization.");
        }
    }

    private Role ensureRoleExists(String roleName, String description) {
        return roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(roleName)
                        .description(description)
                        .build()));
    }
}
