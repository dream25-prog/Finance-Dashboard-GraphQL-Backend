package com.financedashboard.resolver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.financedashboard.domain.Role;
import com.financedashboard.domain.UserStatus;
import com.financedashboard.graphql.model.output.UserView;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.gateway.UserGateway;
import com.financedashboard.security.AuthenticatedUser;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserResolverTest {
    @Mock
    private UserGateway userGateway;

    private UserResolver userResolver;
    private RequestContext requestContext;

    @BeforeEach
    void setUp() {
        userResolver = new UserResolver(userGateway);
        requestContext = new RequestContext(
                "tenant-a",
                "token-admin",
                Map.of("authorization", "Bearer token-admin"),
                new AuthenticatedUser(1L, "admin@finance.local", Role.ADMIN, UserStatus.ACTIVE));
    }

    @Test
    void meDelegatesToGateway() {
        UserView me = new UserView(1L, "System Admin", "admin@finance.local", "ADMIN", "ACTIVE", "2026-04-06T10:15:30Z");
        when(userGateway.me(requestContext)).thenReturn(CompletableFuture.completedFuture(me));

        UserView result = userResolver.me(requestContext).join();

        assertSame(me, result);
        verify(userGateway).me(requestContext);
    }

    @Test
    void usersDelegatesToGateway() {
        List<UserView> users = List.of(
                new UserView(1L, "System Admin", "admin@finance.local", "ADMIN", "ACTIVE", "2026-04-06T10:15:30Z"),
                new UserView(2L, "Data Analyst", "analyst@finance.local", "ANALYST", "ACTIVE", "2026-04-06T10:16:30Z"));
        when(userGateway.users(requestContext)).thenReturn(CompletableFuture.completedFuture(users));

        List<UserView> result = userResolver.users(requestContext).join();

        assertEquals(2, result.size());
        assertSame(users, result);
        verify(userGateway).users(requestContext);
    }
}
