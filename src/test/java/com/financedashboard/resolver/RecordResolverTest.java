package com.financedashboard.resolver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.financedashboard.domain.RecordType;
import com.financedashboard.domain.Role;
import com.financedashboard.domain.UserStatus;
import com.financedashboard.graphql.model.input.CreateRecordInput;
import com.financedashboard.graphql.model.input.RecordFilterInput;
import com.financedashboard.graphql.model.input.UpdateRecordInput;
import com.financedashboard.graphql.model.output.RecordConnection;
import com.financedashboard.graphql.model.output.RecordView;
import com.financedashboard.infrastructure.graphql.context.RequestContext;
import com.financedashboard.infrastructure.graphql.gateway.DashboardGateway;
import com.financedashboard.infrastructure.graphql.gateway.RecordGateway;
import com.financedashboard.infrastructure.graphql.runtime.ResolverInputValidator;
import com.financedashboard.security.AuthenticatedUser;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecordResolverTest {
    @Mock
    private RecordGateway recordGateway;

    @Mock
    private DashboardGateway dashboardGateway;

    @Mock
    private ResolverInputValidator inputValidator;

    private RecordResolver recordResolver;
    private RequestContext requestContext;

    @BeforeEach
    void setUp() {
        recordResolver = new RecordResolver(recordGateway, dashboardGateway, inputValidator);
        requestContext = new RequestContext(
                "tenant-a",
                "token-123",
                Map.of("authorization", "Bearer token-123"),
                new AuthenticatedUser(1L, "admin@finance.local", Role.ADMIN, UserStatus.ACTIVE));
    }

    @Test
    void recordsDelegatesToGatewayWithoutValidation() {
        RecordFilterInput filter = new RecordFilterInput(RecordType.EXPENSE, "Utilities", "bill", "2026-04-01", "2026-04-30",
                new BigDecimal("10"), new BigDecimal("500"), false, 0, 20);
        RecordConnection connection = new RecordConnection(List.of(sampleRecord()), 1, 1, 0, 20, false, false);
        when(recordGateway.records(requestContext, filter)).thenReturn(CompletableFuture.completedFuture(connection));

        RecordConnection result = recordResolver.records(requestContext, filter).join();

        assertSame(connection, result);
        verify(recordGateway).records(requestContext, filter);
        verify(inputValidator, never()).validate(filter);
    }

    @Test
    void createRecordValidatesAndInvalidatesDashboardCache() {
        CreateRecordInput input = new CreateRecordInput(new BigDecimal("220.50"), RecordType.EXPENSE, "Utilities", "2026-04-06", "Internet bill");
        RecordView record = sampleRecord();
        when(inputValidator.validate(input)).thenReturn(input);
        when(recordGateway.create(requestContext, input)).thenReturn(CompletableFuture.completedFuture(record));

        RecordView result = recordResolver.createRecord(requestContext, input).join();

        assertSame(record, result);
        verify(inputValidator).validate(input);
        verify(recordGateway).create(requestContext, input);
        verify(dashboardGateway).invalidate();
    }

    @Test
    void updateRecordValidatesAndInvalidatesDashboardCache() {
        UpdateRecordInput input = new UpdateRecordInput(new BigDecimal("199.99"), RecordType.EXPENSE, "Software", "2026-04-07", "License renewal");
        RecordView record = sampleRecord();
        when(inputValidator.validate(input)).thenReturn(input);
        when(recordGateway.update(requestContext, 8L, input)).thenReturn(CompletableFuture.completedFuture(record));

        RecordView result = recordResolver.updateRecord(requestContext, 8L, input).join();

        assertSame(record, result);
        verify(inputValidator).validate(input);
        verify(recordGateway).update(requestContext, 8L, input);
        verify(dashboardGateway).invalidate();
    }

    @Test
    void deleteRecordInvalidatesDashboardCacheAfterSuccess() {
        when(recordGateway.delete(requestContext, 8L)).thenReturn(CompletableFuture.completedFuture(true));

        boolean result = recordResolver.deleteRecord(requestContext, 8L).join();

        assertEquals(true, result);
        verify(recordGateway).delete(requestContext, 8L);
        verify(dashboardGateway).invalidate();
    }

    @Test
    void recordDelegatesToGateway() {
        RecordView record = sampleRecord();
        when(recordGateway.record(requestContext, 11L)).thenReturn(CompletableFuture.completedFuture(record));

        RecordView result = recordResolver.record(requestContext, 11L).join();

        assertSame(record, result);
        verify(recordGateway).record(requestContext, 11L);
    }

    private RecordView sampleRecord() {
        return new RecordView(
                11L,
                new BigDecimal("220.50"),
                "EXPENSE",
                "Utilities",
                "2026-04-06",
                "Internet bill",
                false,
                "2026-04-06T10:15:30Z",
                "2026-04-06T10:15:30Z",
                1L,
                "System Admin");
    }
}
