package com.financedashboard.infrastructure.graphql.runtime;

import com.financedashboard.exception.AppException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

@Component
public class ResolverInputValidator {
    private final Validator validator;

    public ResolverInputValidator(Validator validator) {
        this.validator = validator;
    }

    public <T> T validate(T input) {
        if (input == null) {
            return null;
        }
        Set<ConstraintViolation<T>> violations = validator.validate(input);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
                    .sorted()
                    .collect(Collectors.joining(", "));
            throw new AppException(message, ErrorType.BAD_REQUEST);
        }
        return input;
    }
}
