package com.financedashboard.infrastructure.graphql.runtime;

import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.context.GraphQlAuthContext;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RequestScopedExecutor {
    @Bean
    Executor graphqlResolverExecutor() {
        return Executors.newFixedThreadPool(8);
    }

    public <T> CompletableFuture<T> executeAsync(RequestContext context, Executor executor, Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(() -> {
            if (context != null && context.authenticatedUser() != null) {
                GraphQlAuthContext.set(context.authenticatedUser());
            }
            try {
                return supplier.get();
            } finally {
                GraphQlAuthContext.clear();
            }
        }, executor);
    }
}
