package com.financedashboard.graphql.model.output;

import java.math.BigDecimal;

public record TrendPointView(String period, BigDecimal netAmount) {
}
