package com.financedashboard.graphql.model.input;

import com.financedashboard.domain.Role;
import com.financedashboard.domain.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterInput(
        @NotBlank @Size(max = 120) String name,
        @Email @NotBlank String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        Role role,
        UserStatus status) {
}
