package com.example.userservice.service;

import com.example.common.api.PageResult;
import com.example.common.exception.BusinessException;
import com.example.common.security.JwtService;
import com.example.userservice.dto.CreateUserRequest;
import com.example.userservice.dto.LoginRequest;
import com.example.userservice.dto.LoginResponse;
import com.example.userservice.dto.UpdateUserRequest;
import com.example.userservice.dto.UserView;
import com.example.userservice.entity.UserEntity;
import com.example.userservice.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;

/**
 * 用户与登录业务逻辑。
 */
@Service
public class UserService {

    private static final Set<String> ROLES = Set.of("ADMIN", "USER");
    private static final Set<String> STATUSES = Set.of("ACTIVE", "DISABLED");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String username = request.username().trim();
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.unauthorized("用户名或密码错误"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw BusinessException.unauthorized("用户名或密码错误");
        }
        if ("DISABLED".equals(user.getStatus())) {
            throw BusinessException.forbidden("账号已被禁用，请联系管理员");
        }

        String token = jwtService.generateToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, "Bearer", jwtService.getExpirationSeconds(), UserView.from(user));
    }

    @Transactional(readOnly = true)
    public UserView me(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.unauthorized("用户不存在或已被删除"));
        if ("DISABLED".equals(user.getStatus())) {
            throw BusinessException.unauthorized("账号已被禁用");
        }
        return UserView.from(user);
    }

    @Transactional(readOnly = true)
    public PageResult<UserView> list(String keyword, String role, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String normalizedKeyword = normalizeKeyword(keyword);
        String normalizedRole = normalizeRoleFilter(role);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "id"));
        Page<UserEntity> result = userRepository.search(normalizedKeyword, normalizedRole, pageable);
        return PageResult.of(
                result.getContent().stream().map(UserView::from).toList(),
                safePage,
                safeSize,
                result.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    public UserView getById(Long id) {
        return UserView.from(findUser(id));
    }

    @Transactional
    public UserView create(CreateUserRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw BusinessException.conflict("用户名已存在: " + username);
        }
        String role = normalizeRole(request.role(), "USER");
        UserEntity user = new UserEntity(
                username,
                passwordEncoder.encode(request.password()),
                request.nickname().trim(),
                request.email().trim(),
                role,
                "ACTIVE",
                Instant.now()
        );
        return UserView.from(userRepository.save(user));
    }

    @Transactional
    public UserView update(Long id, UpdateUserRequest request, Long currentUserId) {
        UserEntity user = findUser(id);
        String role = request.role() == null
                ? user.getRole()
                : normalizeRole(request.role(), user.getRole());
        String status = request.status() == null
                ? user.getStatus()
                : normalizeStatus(request.status());

        if (id.equals(currentUserId)) {
            if (!"ACTIVE".equals(status)) {
                throw BusinessException.badRequest("不能禁用当前登录账号");
            }
            if (!user.getRole().equals(role)) {
                throw BusinessException.badRequest("不能修改当前登录账号的角色");
            }
        }

        user.setNickname(request.nickname().trim());
        user.setEmail(request.email().trim());
        user.setRole(role);
        user.setStatus(status);

        if (request.password() != null && !request.password().isBlank()) {
            if (request.password().length() < 6 || request.password().length() > 100) {
                throw BusinessException.badRequest("password 长度必须为 6-100");
            }
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return UserView.from(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id, Long currentUserId) {
        if (id.equals(currentUserId)) {
            throw BusinessException.badRequest("不能删除当前登录账号");
        }
        UserEntity user = findUser(id);
        userRepository.delete(user);
    }

    private UserEntity findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("用户不存在: " + id));
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return null;
        }
        String trimmed = keyword.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeRoleFilter(String role) {
        if (role == null || role.isBlank()) {
            return null;
        }
        return normalizeRole(role, null);
    }

    private String normalizeRole(String role, String defaultRole) {
        if (role == null || role.isBlank()) {
            return defaultRole;
        }
        String normalized = role.trim().toUpperCase();
        if (!ROLES.contains(normalized)) {
            throw BusinessException.badRequest("role 必须是 ADMIN 或 USER");
        }
        return normalized;
    }

    private String normalizeStatus(String status) {
        String normalized = status.trim().toUpperCase();
        if (!STATUSES.contains(normalized)) {
            throw BusinessException.badRequest("status 必须是 ACTIVE 或 DISABLED");
        }
        return normalized;
    }
}
