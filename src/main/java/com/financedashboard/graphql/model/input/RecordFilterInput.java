package com.financedashboard.graphql.model.input;

import com.financedashboard.domain.RecordType;
import java.math.BigDecimal;

public record RecordFilterInput(
        RecordType type,
        String category,
        String search,
        String fromDate,
        String toDate,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        Boolean includeDeleted,
        Integer page,
        Integer size) {
}
