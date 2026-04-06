package com.financedashboard.resolver;

import com.financedashboard.graphql.model.output.DashboardSummaryView;
import com.financedashboard.infrastructure.graphql.gateway.DashboardGateway;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import java.util.concurrent.CompletableFuture;

public class DashboardResolver {
    private final DashboardGateway dashboardGateway;

    public DashboardResolver(DashboardGateway dashboardGateway) {
        this.dashboardGateway = dashboardGateway;
    }

    public CompletableFuture<DashboardSummaryView> dashboardSummary(RequestContext context) {
        return dashboardGateway.summary(context);
    }
}
