package com.financedashboard.resolver;

import com.financedashboard.graphql.model.input.CreateRecordInput;
import com.financedashboard.graphql.model.input.RecordFilterInput;
import com.financedashboard.graphql.model.input.UpdateRecordInput;
import com.financedashboard.graphql.model.output.RecordConnection;
import com.financedashboard.graphql.model.output.RecordView;
import com.financedashboard.infrastructure.graphql.gateway.DashboardGateway;
import com.financedashboard.infrastructure.graphql.gateway.RecordGateway;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.runtime.ResolverInputValidator;
import java.util.concurrent.CompletableFuture;

public class RecordResolver {
    private final RecordGateway recordGateway;
    private final DashboardGateway dashboardGateway;
    private final ResolverInputValidator inputValidator;

    public RecordResolver(
            RecordGateway recordGateway,
            DashboardGateway dashboardGateway,
            ResolverInputValidator inputValidator) {
        this.recordGateway = recordGateway;
        this.dashboardGateway = dashboardGateway;
        this.inputValidator = inputValidator;
    }

    public CompletableFuture<RecordConnection> records(RequestContext context, RecordFilterInput filter) {
        return recordGateway.records(context, filter);
    }

    public CompletableFuture<RecordView> record(RequestContext context, Long id) {
        return recordGateway.record(context, id);
    }

    public CompletableFuture<RecordView> createRecord(RequestContext context, CreateRecordInput input) {
        return recordGateway.create(context, inputValidator.validate(input))
                .thenApply(result -> {
                    dashboardGateway.invalidate();
                    return result;
                });
    }

    public CompletableFuture<RecordView> updateRecord(RequestContext context, Long id, UpdateRecordInput input) {
        return recordGateway.update(context, id, inputValidator.validate(input))
                .thenApply(result -> {
                    dashboardGateway.invalidate();
                    return result;
                });
    }

    public CompletableFuture<Boolean> deleteRecord(RequestContext context, Long id) {
        return recordGateway.delete(context, id)
                .thenApply(result -> {
                    dashboardGateway.invalidate();
                    return result;
                });
    }
}
