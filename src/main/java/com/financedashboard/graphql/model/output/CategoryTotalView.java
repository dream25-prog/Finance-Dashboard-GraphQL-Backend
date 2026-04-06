package com.financedashboard.graphql.model.output;

import java.math.BigDecimal;

public record CategoryTotalView(String key, BigDecimal amount) {
}
