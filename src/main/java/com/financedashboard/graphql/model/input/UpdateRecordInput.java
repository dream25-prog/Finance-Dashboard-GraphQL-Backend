package com.financedashboard.graphql.model.input;

import com.financedashboard.domain.RecordType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UpdateRecordInput(
        @DecimalMin("0.0") BigDecimal amount,
        RecordType type,
        @Size(max = 80) String category,
        String date,
        @Size(max = 500) String notes) {
}
