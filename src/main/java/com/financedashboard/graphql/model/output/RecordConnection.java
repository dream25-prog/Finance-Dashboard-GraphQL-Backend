package com.financedashboard.graphql.model.output;

import java.util.List;

public record RecordConnection(
        List<RecordView> items,
        long totalElements,
        int totalPages,
        int page,
        int size,
        boolean hasNext,
        boolean hasPrevious) {
}
