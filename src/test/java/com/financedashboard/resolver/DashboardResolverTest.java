package com.financedashboard.resolver;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.financedashboard.domain.Role;
import com.financedashboard.domain.UserStatus;
import com.financedashboard.graphql.model.output.DashboardSummaryView;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.gateway.DashboardGateway;
import com.financedashboard.security.AuthenticatedUser;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardResolverTest {
    @Mock
    private DashboardGateway dashboardGateway;

    private DashboardResolver dashboardResolver;
    private RequestContext requestContext;

    @BeforeEach
    void setUp() {
        dashboardResolver = new DashboardResolver(dashboardGateway);
        requestContext = new RequestContext(
                "tenant-a",
                "token-analyst",
                Map.of("authorization", "Bearer token-analyst"),
                new AuthenticatedUser(2L, "analyst@finance.local", Role.ANALYST, UserStatus.ACTIVE));
    }

    @Test
    void dashboardSummaryDelegatesToGateway() {
        DashboardSummaryView summary = new DashboardSummaryView(
                new BigDecimal("5800.00"),
                new BigDecimal("1591.25"),
                new BigDecimal("4208.75"),
                5L,
                List.of(),
                List.of(),
                List.of());
        when(dashboardGateway.summary(requestContext)).thenReturn(CompletableFuture.completedFuture(summary));

        DashboardSummaryView result = dashboardResolver.dashboardSummary(requestContext).join();

        assertSame(summary, result);
        verify(dashboardGateway).summary(requestContext);
    }
}
