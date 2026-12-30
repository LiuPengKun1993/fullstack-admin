package com.example.userservice.config;

import com.example.userservice.entity.UserEntity;
import com.example.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * 首次启动时初始化初始账号，便于前端直接登录。
 *
 * 初始账号：
 * - admin / Admin@123456（ADMIN）
 * - demo  / Demo@123456（USER）
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        boolean created = false;
        created |= createIfAbsent("admin", "Admin@123456", "系统管理员", "admin@example.com", "ADMIN");
        created |= createIfAbsent("demo", "Demo@123456", "普通用户", "demo@example.com", "USER");
        if (created) {
            log.info("已初始化初始账号：admin / demo");
        }
    }

    private boolean createIfAbsent(String username,
                                   String rawPassword,
                                   String nickname,
                                   String email,
                                   String role) {
        if (userRepository.existsByUsername(username)) {
            return false;
        }
        UserEntity user = new UserEntity(
                username,
                passwordEncoder.encode(rawPassword),
                nickname,
                email,
                role,
                "ACTIVE",
                Instant.now()
        );
        userRepository.save(user);
        return true;
    }
}
