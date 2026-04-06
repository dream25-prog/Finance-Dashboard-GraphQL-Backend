package com.financedashboard.infrastructure.graphql.context;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class RequestContextInterceptor implements WebGraphQlInterceptor {
    @Override
    public Mono<WebGraphQlResponse> intercept(
            org.springframework.graphql.server.WebGraphQlRequest request,
            WebGraphQlInterceptor.Chain chain) {
        Map<String, String> headers = new LinkedHashMap<>();
        request.getHeaders().forEach((key, values) -> headers.put(key, String.join(",", values)));

        String tenantId = request.getHeaders().getFirst("X-Tenant-Id");
        if (tenantId == null || tenantId.isBlank()) {
            tenantId = "default";
        }

        String authToken = request.getHeaders().getFirst("Authorization");
        RequestContext context = new RequestContext(
                tenantId,
                authToken,
                headers,
                GraphQlAuthContext.get());

        request.configureExecutionInput((input, builder) ->
                builder.graphQLContext(graphQLContextBuilder -> graphQLContextBuilder.of("requestContext", context)).build());

        return chain.next(request);
    }
}
