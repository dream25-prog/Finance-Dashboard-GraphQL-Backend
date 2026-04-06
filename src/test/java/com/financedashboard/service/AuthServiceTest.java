package com.financedashboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.financedashboard.domain.Role;
import com.financedashboard.domain.User;
import com.financedashboard.domain.UserStatus;
import com.financedashboard.exception.AppException;
import com.financedashboard.graphql.model.input.LoginInput;
import com.financedashboard.graphql.model.input.RegisterInput;
import com.financedashboard.graphql.model.output.AuthPayload;
import com.financedashboard.repository.UserRepository;
import com.financedashboard.security.AuthenticatedUser;
import com.financedashboard.security.JwtService;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AccessPolicy accessPolicy;

    @InjectMocks
    private AuthService authService;

    private User activeAdmin;

    @BeforeEach
    void setUp() {
        activeAdmin = new User();
        activeAdmin.setId(1L);
        activeAdmin.setName("System Admin");
        activeAdmin.setEmail("admin@finance.local");
        activeAdmin.setPasswordHash("encoded-password");
        activeAdmin.setRole(Role.ADMIN);
        activeAdmin.setStatus(UserStatus.ACTIVE);
        activeAdmin.setCreatedAt(OffsetDateTime.now());
    }

    @Test
    void loginReturnsTokenForActiveUserWithValidPassword() {
        when(userRepository.findByEmailIgnoreCase("admin@finance.local")).thenReturn(Optional.of(activeAdmin));
        when(passwordEncoder.matches("Admin@123", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken(activeAdmin)).thenReturn("jwt-token");

        AuthPayload payload = authService.login(new LoginInput("admin@finance.local", "Admin@123"));

        assertEquals("jwt-token", payload.token());
        assertEquals("admin@finance.local", payload.user().email());
        verify(jwtService).generateToken(activeAdmin);
    }

    @Test
    void loginRejectsInactiveUsers() {
        activeAdmin.setStatus(UserStatus.INACTIVE);
        when(userRepository.findByEmailIgnoreCase("admin@finance.local")).thenReturn(Optional.of(activeAdmin));
        when(passwordEncoder.matches("Admin@123", "encoded-password")).thenReturn(true);

        AppException exception = assertThrows(AppException.class,
                () -> authService.login(new LoginInput("admin@finance.local", "Admin@123")));

        assertEquals("Inactive users cannot sign in", exception.getMessage());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void registerCreatesViewerByDefaultAndLowercasesEmail() {
        when(accessPolicy.requireAdmin()).thenReturn(new AuthenticatedUser(1L, "admin@finance.local", Role.ADMIN, UserStatus.ACTIVE));
        when(userRepository.existsByEmailIgnoreCase("NEW@Example.COM")).thenReturn(false);
        when(passwordEncoder.encode("SecretPass1")).thenReturn("encoded-secret");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(8L);
            user.setCreatedAt(OffsetDateTime.now());
            return user;
        });
        when(jwtService.generateToken(any(User.class))).thenReturn("new-user-token");

        AuthPayload payload = authService.register(new RegisterInput(" New User ", "NEW@Example.COM", "SecretPass1", null, null));

        assertNotNull(payload.user());
        assertEquals("new@example.com", payload.user().email());
        assertEquals("VIEWER", payload.user().role());
        assertEquals("ACTIVE", payload.user().status());
    }
}
