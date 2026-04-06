package com.financedashboard.infrastructure.graphql.gateway;

import com.financedashboard.graphql.model.output.UserView;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.runtime.RequestScopedExecutor;
import com.financedashboard.infrastructure.graphql.runtime.SimpleCircuitBreaker;
import com.financedashboard.service.UserService;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import org.springframework.stereotype.Component;

@Component
public class UserGateway {
    private final UserService userService;
    private final RequestScopedExecutor requestScopedExecutor;
    private final Executor graphqlResolverExecutor;
    private final SimpleCircuitBreaker breaker = new SimpleCircuitBreaker(3, Duration.ofSeconds(15));

    public UserGateway(UserService userService, RequestScopedExecutor requestScopedExecutor, Executor graphqlResolverExecutor) {
        this.userService = userService;
        this.requestScopedExecutor = requestScopedExecutor;
        this.graphqlResolverExecutor = graphqlResolverExecutor;
    }

    public CompletableFuture<UserView> me(RequestContext context) {
        return requestScopedExecutor.executeAsync(context, graphqlResolverExecutor, () -> breaker.execute(userService::currentUser));
    }

    public CompletableFuture<List<UserView>> users(RequestContext context) {
        return requestScopedExecutor.executeAsync(context, graphqlResolverExecutor, () -> breaker.execute(userService::listUsers));
    }
}
