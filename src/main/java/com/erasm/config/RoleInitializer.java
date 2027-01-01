package com.erasm.config;

import com.erasm.enums.RoleType;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RoleInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (RoleType role : RoleType.values()) {
            jdbc.update("""
                    INSERT INTO roles (role_name, created_at, updated_at)
                    VALUES (?, NOW(), NOW()) ON DUPLICATE KEY UPDATE role_id = role_id
                    """, role.name());
        }
    }
}
