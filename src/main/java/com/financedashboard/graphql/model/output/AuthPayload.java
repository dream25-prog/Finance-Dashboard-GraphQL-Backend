package com.financedashboard.graphql.model.output;

import com.financedashboard.domain.User;

public record AuthPayload(String token, UserView user) {
    public static AuthPayload of(String token, User user) {
        return new AuthPayload(token, UserView.from(user));
    }
}
