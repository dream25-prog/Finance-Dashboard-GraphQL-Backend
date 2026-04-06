package com.financedashboard.security;

import com.financedashboard.domain.Role;
import com.financedashboard.domain.UserStatus;

public record AuthenticatedUser(
        Long id,
        String email,
        Role role,
        UserStatus status) {
}
