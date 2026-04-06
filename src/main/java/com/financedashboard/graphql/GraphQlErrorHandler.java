package com.financedashboard.graphql;

import com.financedashboard.exception.AppException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.stereotype.Controller;

@Controller
public class GraphQlErrorHandler {
    @GraphQlExceptionHandler(AppException.class)
    public GraphQLError handleAppException(AppException ex) {
        return GraphqlErrorBuilder.newError()
                .message(ex.getMessage())
                .errorType(ex.getErrorType())
                .build();
    }
}
