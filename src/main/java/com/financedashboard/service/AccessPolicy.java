package com.financedashboard.service;

import com.financedashboard.infrastructure.graphql.context.GraphQlAuthContext;
import com.financedashboard.domain.Role;
import com.financedashboard.domain.UserStatus;
import com.financedashboard.exception.AppException;
import com.financedashboard.security.AuthenticatedUser;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

@Component
public class AccessPolicy {
    public AuthenticatedUser requireAuthenticated() {
        AuthenticatedUser current = GraphQlAuthContext.get();
        if (current == null) {
            throw new AppException("Authentication required", ErrorType.UNAUTHORIZED);
        }
        if (current.status() != UserStatus.ACTIVE) {
            throw new AppException("Inactive users cannot access this resource", ErrorType.FORBIDDEN);
        }
        return current;
    }

    public AuthenticatedUser requireAny(Role... roles) {
        AuthenticatedUser current = requireAuthenticated();
        for (Role role : roles) {
            if (current.role() == role) {
                return current;
            }
        }
        throw new AppException("Insufficient permissions", ErrorType.FORBIDDEN);
    }

    public AuthenticatedUser requireAdmin() {
        return requireAny(Role.ADMIN);
    }
}
