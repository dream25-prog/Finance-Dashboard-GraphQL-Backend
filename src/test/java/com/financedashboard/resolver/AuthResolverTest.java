package com.financedashboard.resolver;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.financedashboard.domain.Role;
import com.financedashboard.domain.User;
import com.financedashboard.domain.UserStatus;
import com.financedashboard.graphql.model.input.LoginInput;
import com.financedashboard.graphql.model.input.RegisterInput;
import com.financedashboard.graphql.model.output.AuthPayload;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.runtime.ResolverInputValidator;
import com.financedashboard.infrastructure.graphql.gateway.AuthGateway;
import com.financedashboard.security.AuthenticatedUser;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthResolverTest {
    @Mock
    private AuthGateway authGateway;

    @Mock
    private ResolverInputValidator inputValidator;

    private AuthResolver authResolver;
    private RequestContext requestContext;

    @BeforeEach
    void setUp() {
        authResolver = new AuthResolver(authGateway, inputValidator);
        requestContext = new RequestContext(
                "tenant-a",
                "token-123",
                Map.of("x-tenant-id", "tenant-a"),
                new AuthenticatedUser(1L, "admin@finance.local", Role.ADMIN, UserStatus.ACTIVE));
    }

    @Test
    void loginValidatesInputBeforeDelegatingToGateway() {
        LoginInput input = new LoginInput("admin@finance.local", "Admin@123");
        AuthPayload payload = AuthPayload.of("jwt-token", sampleUser(1L, "admin@finance.local", Role.ADMIN));
        when(inputValidator.validate(input)).thenReturn(input);
        when(authGateway.login(requestContext, input)).thenReturn(CompletableFuture.completedFuture(payload));

        AuthPayload result = authResolver.login(requestContext, input).join();

        assertSame(payload, result);
        verify(inputValidator).validate(input);
        verify(authGateway).login(requestContext, input);
    }

    @Test
    void registerValidatesInputBeforeDelegatingToGateway() {
        RegisterInput input = new RegisterInput("New User", "new@finance.local", "SecretPass1", Role.VIEWER, UserStatus.ACTIVE);
        AuthPayload payload = AuthPayload.of("new-token", sampleUser(2L, "new@finance.local", Role.VIEWER));
        when(inputValidator.validate(input)).thenReturn(input);
        when(authGateway.register(requestContext, input)).thenReturn(CompletableFuture.completedFuture(payload));

        AuthPayload result = authResolver.registerUser(requestContext, input).join();

        assertSame(payload, result);
        verify(inputValidator).validate(input);
        verify(authGateway).register(requestContext, input);
    }

    private User sampleUser(Long id, String email, Role role) {
        User user = new User();
        user.setId(id);
        user.setName("Sample User");
        user.setEmail(email);
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(OffsetDateTime.now());
        return user;
    }
}
