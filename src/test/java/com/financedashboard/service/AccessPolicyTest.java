package com.financedashboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.financedashboard.domain.Role;
import com.financedashboard.domain.UserStatus;
import com.financedashboard.exception.AppException;
import com.financedashboard.infrastructure.graphql.context.GraphQlAuthContext;
import com.financedashboard.security.AuthenticatedUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class AccessPolicyTest {
    private final AccessPolicy accessPolicy = new AccessPolicy();

    @AfterEach
    void tearDown() {
        GraphQlAuthContext.clear();
    }

    @Test
    void requireAuthenticatedReturnsCurrentUser() {
        AuthenticatedUser current = new AuthenticatedUser(1L, "analyst@finance.local", Role.ANALYST, UserStatus.ACTIVE);
        GraphQlAuthContext.set(current);

        AuthenticatedUser result = accessPolicy.requireAuthenticated();

        assertSame(current, result);
    }

    @Test
    void requireAdminRejectsNonAdminUser() {
        GraphQlAuthContext.set(new AuthenticatedUser(2L, "viewer@finance.local", Role.VIEWER, UserStatus.ACTIVE));

        AppException exception = assertThrows(AppException.class, accessPolicy::requireAdmin);

        assertEquals("Insufficient permissions", exception.getMessage());
    }

    @Test
    void requireAuthenticatedRejectsInactiveUser() {
        GraphQlAuthContext.set(new AuthenticatedUser(3L, "inactive@finance.local", Role.ADMIN, UserStatus.INACTIVE));

        AppException exception = assertThrows(AppException.class, accessPolicy::requireAuthenticated);

        assertEquals("Inactive users cannot access this resource", exception.getMessage());
    }
}
