package com.financedashboard.graphql.model.output;

import com.financedashboard.domain.FinancialRecord;
import java.math.BigDecimal;

public record RecordView(
        Long id,
        BigDecimal amount,
        String type,
        String category,
        String date,
        String notes,
        boolean deleted,
        String createdAt,
        String updatedAt,
        Long createdById,
        String createdByName) {
    public static RecordView from(FinancialRecord record) {
        return new RecordView(
                record.getId(),
                record.getAmount(),
                record.getType().name(),
                record.getCategory(),
                record.getDate().toString(),
                record.getNotes(),
                record.isDeleted(),
                record.getCreatedAt().toString(),
                record.getUpdatedAt().toString(),
                record.getCreatedBy().getId(),
                record.getCreatedBy().getName());
    }
}
