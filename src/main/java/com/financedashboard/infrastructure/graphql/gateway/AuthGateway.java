package com.financedashboard.infrastructure.graphql.gateway;

import com.financedashboard.graphql.model.input.LoginInput;
import com.financedashboard.graphql.model.input.RegisterInput;
import com.financedashboard.graphql.model.output.AuthPayload;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.runtime.RequestScopedExecutor;
import com.financedashboard.infrastructure.graphql.runtime.SimpleCircuitBreaker;
import com.financedashboard.service.AuthService;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import org.springframework.stereotype.Component;

@Component
public class AuthGateway {
    private final AuthService authService;
    private final RequestScopedExecutor requestScopedExecutor;
    private final Executor graphqlResolverExecutor;
    private final SimpleCircuitBreaker breaker = new SimpleCircuitBreaker(3, Duration.ofSeconds(15));

    public AuthGateway(AuthService authService, RequestScopedExecutor requestScopedExecutor, Executor graphqlResolverExecutor) {
        this.authService = authService;
        this.requestScopedExecutor = requestScopedExecutor;
        this.graphqlResolverExecutor = graphqlResolverExecutor;
    }

    public CompletableFuture<AuthPayload> login(RequestContext context, LoginInput input) {
        return requestScopedExecutor.executeAsync(context, graphqlResolverExecutor, () -> breaker.execute(() -> authService.login(input)));
    }

    public CompletableFuture<AuthPayload> register(RequestContext context, RegisterInput input) {
        return requestScopedExecutor.executeAsync(context, graphqlResolverExecutor, () -> breaker.execute(() -> authService.register(input)));
    }
}
