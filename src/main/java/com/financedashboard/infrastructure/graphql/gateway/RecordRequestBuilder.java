package com.financedashboard.infrastructure.graphql.gateway;

import com.financedashboard.graphql.model.input.RecordFilterInput;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class RecordRequestBuilder {
    public RecordFilterInput normalize(RecordFilterInput filter) {
        if (filter == null) {
            return new RecordFilterInput(null, null, null, null, null, null, null, false, 0, 20);
        }
        return new RecordFilterInput(
                filter.type(),
                trim(filter.category()),
                trim(filter.search()),
                trim(filter.fromDate()),
                trim(filter.toDate()),
                filter.minAmount(),
                filter.maxAmount(),
                Objects.requireNonNullElse(filter.includeDeleted(), false),
                filter.page() == null ? 0 : filter.page(),
                filter.size() == null ? 20 : filter.size());
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
