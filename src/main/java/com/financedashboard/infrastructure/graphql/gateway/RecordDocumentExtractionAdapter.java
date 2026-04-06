package com.financedashboard.infrastructure.graphql.gateway;

import com.financedashboard.graphql.model.output.RecordConnection;
import com.financedashboard.graphql.model.output.RecordView;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RecordDocumentExtractionAdapter {
    public RecordConnection normalizeConnection(RecordConnection connection) {
        List<RecordView> normalized = connection.items().stream()
                .map(this::normalizeRecord)
                .toList();
        return new RecordConnection(
                normalized,
                connection.totalElements(),
                connection.totalPages(),
                connection.page(),
                connection.size(),
                connection.hasNext(),
                connection.hasPrevious());
    }

    public RecordView normalizeRecord(RecordView record) {
        return new RecordView(
                record.id(),
                record.amount(),
                record.type(),
                normalizeText(record.category()),
                record.date(),
                normalizeText(record.notes()),
                record.deleted(),
                record.createdAt(),
                record.updatedAt(),
                record.createdById(),
                normalizeText(record.createdByName()));
    }

    private String normalizeText(String value) {
        return value == null ? null : value.trim();
    }
}
