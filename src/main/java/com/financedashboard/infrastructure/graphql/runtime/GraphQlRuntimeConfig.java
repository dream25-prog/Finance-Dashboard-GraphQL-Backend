package com.financedashboard.infrastructure.graphql.runtime;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financedashboard.graphql.model.input.CreateRecordInput;
import com.financedashboard.graphql.model.input.LoginInput;
import com.financedashboard.graphql.model.input.RecordFilterInput;
import com.financedashboard.graphql.model.input.RegisterInput;
import com.financedashboard.graphql.model.input.UpdateRecordInput;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.gateway.AuthGateway;
import com.financedashboard.infrastructure.graphql.gateway.DashboardGateway;
import com.financedashboard.infrastructure.graphql.gateway.RecordGateway;
import com.financedashboard.infrastructure.graphql.gateway.UserGateway;
import com.financedashboard.resolver.AuthResolver;
import com.financedashboard.resolver.DashboardResolver;
import com.financedashboard.resolver.RecordResolver;
import com.financedashboard.resolver.UserResolver;
import graphql.scalars.ExtendedScalars;
import graphql.schema.DataFetchingEnvironment;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;

@Configuration
public class GraphQlRuntimeConfig {
    @Bean
    AuthResolver authResolver(AuthGateway authGateway, ResolverInputValidator inputValidator) {
        return new AuthResolver(authGateway, inputValidator);
    }

    @Bean
    UserResolver userResolver(UserGateway userGateway) {
        return new UserResolver(userGateway);
    }

    @Bean
    RecordResolver recordResolver(
            RecordGateway recordGateway,
            DashboardGateway dashboardGateway,
            ResolverInputValidator inputValidator) {
        return new RecordResolver(recordGateway, dashboardGateway, inputValidator);
    }

    @Bean
    DashboardResolver dashboardResolver(DashboardGateway dashboardGateway) {
        return new DashboardResolver(dashboardGateway);
    }

    @Bean
    RuntimeWiringConfigurer runtimeWiringConfigurer(
            ObjectMapper objectMapper,
            AuthResolver authResolver,
            UserResolver userResolver,
            RecordResolver recordResolver,
            DashboardResolver dashboardResolver) {
        return wiringBuilder -> wiringBuilder
                .scalar(ExtendedScalars.GraphQLBigDecimal)
                .scalar(ExtendedScalars.GraphQLLong)
                .type("Query", typeWiring -> typeWiring
                        .dataFetcher("me", environment -> userResolver.me(requestContext(environment)))
                        .dataFetcher("users", environment -> userResolver.users(requestContext(environment)))
                        .dataFetcher("records", environment -> recordResolver.records(
                                requestContext(environment),
                                bind(environment, "filter", RecordFilterInput.class, objectMapper)))
                        .dataFetcher("record", environment -> recordResolver.record(
                                requestContext(environment),
                                idArgument(environment, "id")))
                        .dataFetcher("dashboardSummary", environment -> dashboardResolver.dashboardSummary(requestContext(environment))))
                .type("Mutation", typeWiring -> typeWiring
                        .dataFetcher("login", environment -> authResolver.login(
                                requestContext(environment),
                                bind(environment, "input", LoginInput.class, objectMapper)))
                        .dataFetcher("registerUser", environment -> authResolver.registerUser(
                                requestContext(environment),
                                bind(environment, "input", RegisterInput.class, objectMapper)))
                        .dataFetcher("createRecord", environment -> recordResolver.createRecord(
                                requestContext(environment),
                                bind(environment, "input", CreateRecordInput.class, objectMapper)))
                        .dataFetcher("updateRecord", environment -> recordResolver.updateRecord(
                                requestContext(environment),
                                idArgument(environment, "id"),
                                bind(environment, "input", UpdateRecordInput.class, objectMapper)))
                        .dataFetcher("deleteRecord", environment -> recordResolver.deleteRecord(
                                requestContext(environment),
                                idArgument(environment, "id"))));
    }

    private <T> T bind(DataFetchingEnvironment environment, String name, Class<T> type, ObjectMapper objectMapper) {
        Object raw = environment.getArgument(name);
        if (raw == null) {
            return null;
        }
        if (type.isInstance(raw)) {
            return type.cast(raw);
        }
        if (raw instanceof Map<?, ?> map) {
            return objectMapper.convertValue(map, type);
        }
        return objectMapper.convertValue(raw, type);
    }

    private RequestContext requestContext(DataFetchingEnvironment environment) {
        return environment.getGraphQlContext().get("requestContext");
    }

    private Long idArgument(DataFetchingEnvironment environment, String name) {
        Object raw = environment.getArgument(name);
        if (raw instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(raw));
    }
}
