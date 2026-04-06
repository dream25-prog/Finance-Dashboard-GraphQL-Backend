package com.financedashboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.financedashboard.domain.FinancialRecord;
import com.financedashboard.domain.RecordType;
import com.financedashboard.domain.Role;
import com.financedashboard.domain.User;
import com.financedashboard.domain.UserStatus;
import com.financedashboard.exception.AppException;
import com.financedashboard.graphql.model.input.CreateRecordInput;
import com.financedashboard.graphql.model.input.RecordFilterInput;
import com.financedashboard.graphql.model.output.RecordConnection;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.UserRepository;
import com.financedashboard.security.AuthenticatedUser;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class RecordServiceTest {
    @Mock
    private FinancialRecordRepository recordRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccessPolicy accessPolicy;

    @InjectMocks
    private RecordService recordService;

    private User adminUser;

    @BeforeEach
    void setUp() {
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setName("System Admin");
        adminUser.setEmail("admin@finance.local");
        adminUser.setRole(Role.ADMIN);
        adminUser.setStatus(UserStatus.ACTIVE);
        adminUser.setCreatedAt(OffsetDateTime.now());
    }

    @Test
    void listRecordsUsesDefaultPaginationWhenFilterIsNull() {
        FinancialRecord record = sampleRecord(5L, "Utilities", new BigDecimal("150.75"), adminUser);
        when(accessPolicy.requireAny(Role.ADMIN, Role.ANALYST))
                .thenReturn(new AuthenticatedUser(1L, "admin@finance.local", Role.ADMIN, UserStatus.ACTIVE));
        when(recordRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenAnswer(invocation -> {
                    Pageable pageable = invocation.getArgument(1);
                    assertEquals(0, pageable.getPageNumber());
                    assertEquals(20, pageable.getPageSize());
                    return new PageImpl<>(List.of(record), pageable, 1);
                });

        RecordConnection connection = recordService.listRecords(null);

        assertEquals(1, connection.totalElements());
        assertEquals("Utilities", connection.items().get(0).category());
        assertEquals("System Admin", connection.items().get(0).createdByName());
    }

    @Test
    void createRecordTrimsFieldsAndUsesAuthenticatedAdmin() {
        when(accessPolicy.requireAdmin())
                .thenReturn(new AuthenticatedUser(1L, "admin@finance.local", Role.ADMIN, UserStatus.ACTIVE));
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));
        when(recordRepository.save(any(FinancialRecord.class))).thenAnswer(invocation -> {
            FinancialRecord record = invocation.getArgument(0);
            record.setId(11L);
            record.setCreatedAt(OffsetDateTime.now());
            record.setUpdatedAt(OffsetDateTime.now());
            return record;
        });

        var created = recordService.createRecord(new CreateRecordInput(
                new BigDecimal("220.50"),
                RecordType.EXPENSE,
                " Utilities ",
                "2026-04-06",
                " Internet bill "));

        assertEquals("Utilities", created.category());
        assertEquals("Internet bill", created.notes());
        assertEquals("System Admin", created.createdByName());
        verify(recordRepository).save(argThat(record ->
                record.getDate().equals(LocalDate.parse("2026-04-06")) &&
                        record.getCategory().equals("Utilities")));
    }

    @Test
    void createRecordRejectsInvalidDate() {
        when(accessPolicy.requireAdmin())
                .thenReturn(new AuthenticatedUser(1L, "admin@finance.local", Role.ADMIN, UserStatus.ACTIVE));
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));

        AppException exception = assertThrows(AppException.class, () -> recordService.createRecord(
                new CreateRecordInput(new BigDecimal("99.99"), RecordType.EXPENSE, "Software", "06-04-2026", "bad date")));

        assertEquals("Invalid date for date. Expected YYYY-MM-DD", exception.getMessage());
    }

    @Test
    void softDeleteMarksRecordDeletedAndStoresDeletedByUser() {
        FinancialRecord record = sampleRecord(2L, "Rent", new BigDecimal("1200.00"), adminUser);
        when(accessPolicy.requireAdmin())
                .thenReturn(new AuthenticatedUser(1L, "admin@finance.local", Role.ADMIN, UserStatus.ACTIVE));
        when(recordRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(record));
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));

        boolean deleted = recordService.softDeleteRecord(2L);

        assertEquals(true, deleted);
        assertEquals(true, record.isDeleted());
        assertNotNull(record.getDeletedAt());
        assertEquals(adminUser, record.getDeletedBy());
        verify(recordRepository).save(record);
    }

    private FinancialRecord sampleRecord(Long id, String category, BigDecimal amount, User createdBy) {
        FinancialRecord record = new FinancialRecord();
        record.setId(id);
        record.setCategory(category);
        record.setAmount(amount);
        record.setType(RecordType.EXPENSE);
        record.setDate(LocalDate.parse("2026-04-05"));
        record.setCreatedBy(createdBy);
        record.setCreatedAt(OffsetDateTime.now());
        record.setUpdatedAt(OffsetDateTime.now());
        return record;
    }
}
