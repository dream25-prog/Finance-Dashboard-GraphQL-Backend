package com.financedashboard.infrastructure.graphql.context;

import com.financedashboard.security.AuthenticatedUser;
import java.util.Map;

public record RequestContext(
        String tenantId,
        String authToken,
        Map<String, String> headers,
        AuthenticatedUser authenticatedUser) {
}
