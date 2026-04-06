package com.financedashboard.graphql.model.output;

import com.financedashboard.domain.User;
public record UserView(
        Long id,
        String name,
        String email,
        String role,
        String status,
        String createdAt) {
    public static UserView from(User user) {
        return new UserView(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.getStatus().name(),
                user.getCreatedAt().toString());
    }
}
