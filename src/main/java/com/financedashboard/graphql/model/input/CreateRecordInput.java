package com.financedashboard.graphql.model.input;

import com.financedashboard.domain.RecordType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateRecordInput(
        @NotNull @DecimalMin("0.0") BigDecimal amount,
        @NotNull RecordType type,
        @NotBlank @Size(max = 80) String category,
        @NotBlank String date,
        @Size(max = 500) String notes) {
}
