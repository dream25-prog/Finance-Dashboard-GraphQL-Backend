package com.financedashboard.resolver;

import com.financedashboard.graphql.model.input.LoginInput;
import com.financedashboard.graphql.model.input.RegisterInput;
import com.financedashboard.graphql.model.output.AuthPayload;
import com.financedashboard.infrastructure.graphql.gateway.AuthGateway;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.runtime.ResolverInputValidator;
import java.util.concurrent.CompletableFuture;

public class AuthResolver {
    private final AuthGateway authGateway;
    private final ResolverInputValidator inputValidator;

    public AuthResolver(AuthGateway authGateway, ResolverInputValidator inputValidator) {
        this.authGateway = authGateway;
        this.inputValidator = inputValidator;
    }

    public CompletableFuture<AuthPayload> login(RequestContext context, LoginInput input) {
        return authGateway.login(context, inputValidator.validate(input));
    }

    public CompletableFuture<AuthPayload> registerUser(RequestContext context, RegisterInput input) {
        return authGateway.register(context, inputValidator.validate(input));
    }
}
