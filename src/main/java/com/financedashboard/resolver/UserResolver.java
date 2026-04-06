package com.financedashboard.resolver;

import com.financedashboard.graphql.model.output.UserView;
import com.financedashboard.infrastructure.graphql.gateway.UserGateway;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class UserResolver {
    private final UserGateway userGateway;

    public UserResolver(UserGateway userGateway) {
        this.userGateway = userGateway;
    }

    public CompletableFuture<UserView> me(RequestContext context) {
        return userGateway.me(context);
    }

    public CompletableFuture<List<UserView>> users(RequestContext context) {
        return userGateway.users(context);
    }
}
