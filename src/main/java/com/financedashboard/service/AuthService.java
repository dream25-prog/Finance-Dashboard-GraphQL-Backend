package com.financedashboard.service;

import com.financedashboard.graphql.model.input.LoginInput;
import com.financedashboard.graphql.model.input.RegisterInput;
import com.financedashboard.graphql.model.output.AuthPayload;
import com.financedashboard.domain.Role;
import com.financedashboard.domain.User;
import com.financedashboard.domain.UserStatus;
import com.financedashboard.exception.AppException;
import com.financedashboard.repository.UserRepository;
import com.financedashboard.security.JwtService;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AccessPolicy accessPolicy;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AccessPolicy accessPolicy) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.accessPolicy = accessPolicy;
    }

    public AuthPayload login(LoginInput input) {
        User user = userRepository.findByEmailIgnoreCase(input.email())
                .orElseThrow(() -> new AppException("Invalid email or password", ErrorType.UNAUTHORIZED));
        if (!passwordEncoder.matches(input.password(), user.getPasswordHash())) {
            throw new AppException("Invalid email or password", ErrorType.UNAUTHORIZED);
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AppException("Inactive users cannot sign in", ErrorType.FORBIDDEN);
        }
        return AuthPayload.of(jwtService.generateToken(user), user);
    }

    public AuthPayload register(RegisterInput input) {
        accessPolicy.requireAdmin();
        if (userRepository.existsByEmailIgnoreCase(input.email())) {
            throw new AppException("Email already exists", ErrorType.BAD_REQUEST);
        }

        User user = new User();
        user.setName(input.name().trim());
        user.setEmail(input.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(input.password()));
        user.setRole(input.role() == null ? Role.VIEWER : input.role());
        user.setStatus(input.status() == null ? UserStatus.ACTIVE : input.status());

        User saved = userRepository.save(user);
        return AuthPayload.of(jwtService.generateToken(saved), saved);
    }
}
