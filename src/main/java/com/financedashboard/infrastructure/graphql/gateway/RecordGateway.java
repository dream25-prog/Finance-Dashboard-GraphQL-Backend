package com.financedashboard.infrastructure.graphql.gateway;

import com.financedashboard.graphql.model.input.CreateRecordInput;
import com.financedashboard.graphql.model.input.RecordFilterInput;
import com.financedashboard.graphql.model.input.UpdateRecordInput;
import com.financedashboard.graphql.model.output.RecordConnection;
import com.financedashboard.graphql.model.output.RecordView;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.runtime.RequestScopedExecutor;
import com.financedashboard.infrastructure.graphql.runtime.SimpleCircuitBreaker;
import com.financedashboard.service.RecordService;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import org.springframework.stereotype.Component;

@Component
public class RecordGateway {
    private final RecordService recordService;
    private final RequestScopedExecutor requestScopedExecutor;
    private final Executor graphqlResolverExecutor;
    private final RecordRequestBuilder requestBuilder;
    private final RecordDocumentExtractionAdapter adapter;
    private final SimpleCircuitBreaker breaker = new SimpleCircuitBreaker(3, Duration.ofSeconds(15));

    public RecordGateway(
            RecordService recordService,
            RequestScopedExecutor requestScopedExecutor,
            Executor graphqlResolverExecutor,
            RecordRequestBuilder requestBuilder,
            RecordDocumentExtractionAdapter adapter) {
        this.recordService = recordService;
        this.requestScopedExecutor = requestScopedExecutor;
        this.graphqlResolverExecutor = graphqlResolverExecutor;
        this.requestBuilder = requestBuilder;
        this.adapter = adapter;
    }

    public CompletableFuture<RecordConnection> records(RequestContext context, RecordFilterInput filter) {
        RecordFilterInput normalized = requestBuilder.normalize(filter);
        return requestScopedExecutor.executeAsync(context, graphqlResolverExecutor,
                () -> breaker.execute(() -> adapter.normalizeConnection(recordService.listRecords(normalized))));
    }

    public CompletableFuture<RecordView> record(RequestContext context, Long id) {
        return requestScopedExecutor.executeAsync(context, graphqlResolverExecutor,
                () -> breaker.execute(() -> adapter.normalizeRecord(recordService.getRecord(id))));
    }

    public CompletableFuture<RecordView> create(RequestContext context, CreateRecordInput input) {
        return requestScopedExecutor.executeAsync(context, graphqlResolverExecutor,
                () -> breaker.execute(() -> adapter.normalizeRecord(recordService.createRecord(input))));
    }

    public CompletableFuture<RecordView> update(RequestContext context, Long id, UpdateRecordInput input) {
        return requestScopedExecutor.executeAsync(context, graphqlResolverExecutor,
                () -> breaker.execute(() -> adapter.normalizeRecord(recordService.updateRecord(id, input))));
    }

    public CompletableFuture<Boolean> delete(RequestContext context, Long id) {
        return requestScopedExecutor.executeAsync(context, graphqlResolverExecutor,
                () -> breaker.execute(() -> recordService.softDeleteRecord(id)));
    }
}
