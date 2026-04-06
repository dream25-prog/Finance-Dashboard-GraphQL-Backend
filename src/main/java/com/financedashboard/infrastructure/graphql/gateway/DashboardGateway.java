package com.financedashboard.infrastructure.graphql.gateway;

import com.financedashboard.graphql.model.output.DashboardSummaryView;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.runtime.RequestScopedExecutor;
import com.financedashboard.infrastructure.graphql.runtime.SimpleCircuitBreaker;
import com.financedashboard.infrastructure.graphql.runtime.TtlCache;
import com.financedashboard.service.DashboardService;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import org.springframework.stereotype.Component;

@Component
public class DashboardGateway {
    private final DashboardService dashboardService;
    private final RequestScopedExecutor requestScopedExecutor;
    private final Executor graphqlResolverExecutor;
    private final TtlCache<String, DashboardSummaryView> cache = new TtlCache<>(Duration.ofSeconds(20));
    private final SimpleCircuitBreaker breaker = new SimpleCircuitBreaker(3, Duration.ofSeconds(15));

    public DashboardGateway(DashboardService dashboardService, RequestScopedExecutor requestScopedExecutor, Executor graphqlResolverExecutor) {
        this.dashboardService = dashboardService;
        this.requestScopedExecutor = requestScopedExecutor;
        this.graphqlResolverExecutor = graphqlResolverExecutor;
    }

    public CompletableFuture<DashboardSummaryView> summary(RequestContext context) {
        String cacheKey = context == null ? "default:anonymous" : context.tenantId() + ":" + roleKey(context);
        return requestScopedExecutor.executeAsync(context, graphqlResolverExecutor,
                () -> cache.get(cacheKey, () -> breaker.execute(dashboardService::summary)));
    }

    public void invalidate() {
        cache.invalidateAll();
    }

    private String roleKey(RequestContext context) {
        return context.authenticatedUser() == null ? "anonymous" : context.authenticatedUser().role().name();
    }
}
