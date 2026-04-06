package com.financedashboard.service;

import com.financedashboard.graphql.model.input.RecordFilterInput;
import com.financedashboard.domain.FinancialRecord;
import com.financedashboard.exception.AppException;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.graphql.execution.ErrorType;

public final class RecordSpecifications {
    private RecordSpecifications() {
    }

    public static Specification<FinancialRecord> withFilter(RecordFilterInput filter) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            boolean includeDeleted = filter != null && Boolean.TRUE.equals(filter.includeDeleted());

            if (!includeDeleted) {
                predicates.add(cb.isFalse(root.get("deleted")));
            }
            if (filter == null) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }
            if (filter.type() != null) {
                predicates.add(cb.equal(root.get("type"), filter.type()));
            }
            if (filter.category() != null && !filter.category().isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category")), filter.category().trim().toLowerCase()));
            }
            if (filter.search() != null && !filter.search().isBlank()) {
                String search = "%" + filter.search().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("category")), search),
                        cb.like(cb.lower(root.get("notes")), search)));
            }
            if (filter.fromDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("date"), parseDate(filter.fromDate(), "fromDate")));
            }
            if (filter.toDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("date"), parseDate(filter.toDate(), "toDate")));
            }
            if (filter.minAmount() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("amount"), filter.minAmount()));
            }
            if (filter.maxAmount() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("amount"), filter.maxAmount()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static LocalDate parseDate(String value, String fieldName) {
        try {
            return LocalDate.parse(value);
        } catch (Exception ex) {
            throw new AppException("Invalid date for " + fieldName + ". Expected YYYY-MM-DD", ErrorType.BAD_REQUEST);
        }
    }
}
