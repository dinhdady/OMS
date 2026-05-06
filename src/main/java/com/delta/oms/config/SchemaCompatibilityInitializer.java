package com.delta.oms.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
@Slf4j
public class SchemaCompatibilityInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        if (!columnExists("users", "fullName")) {
            return;
        }

        log.warn("Detected legacy column users.fullName. Applying compatibility migration to users.full_name.");

        if (!columnExists("users", "full_name")) {
            jdbcTemplate.execute("""
                    ALTER TABLE users
                    ADD COLUMN full_name VARCHAR(200) NOT NULL DEFAULT ''
                    """);
        }

        jdbcTemplate.execute("""
                UPDATE users
                SET full_name = CASE
                    WHEN (full_name IS NULL OR TRIM(full_name) = '') AND fullName IS NOT NULL THEN fullName
                    ELSE full_name
                END
                """);

        jdbcTemplate.execute("ALTER TABLE users DROP COLUMN fullName");
        log.info("Schema compatibility migration completed for users.full_name.");
    }

    private boolean columnExists(String tableName, String columnName) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.columns
                WHERE table_schema = DATABASE()
                  AND table_name = ?
                  AND column_name = ?
                """, Integer.class, tableName, columnName);
        return count != null && count > 0;
    }
}
