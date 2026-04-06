package com.financedashboard.service;

import com.financedashboard.graphql.model.input.CreateRecordInput;
import com.financedashboard.graphql.model.input.RecordFilterInput;
import com.financedashboard.graphql.model.input.UpdateRecordInput;
import com.financedashboard.graphql.model.output.RecordConnection;
import com.financedashboard.graphql.model.output.RecordView;
import com.financedashboard.domain.FinancialRecord;
import com.financedashboard.domain.Role;
import com.financedashboard.domain.User;
import com.financedashboard.exception.AppException;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.UserRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecordService {
    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;
    private final AccessPolicy accessPolicy;

    public RecordService(FinancialRecordRepository recordRepository, UserRepository userRepository, AccessPolicy accessPolicy) {
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
        this.accessPolicy = accessPolicy;
    }

    public RecordConnection listRecords(RecordFilterInput filter) {
        accessPolicy.requireAny(Role.ADMIN, Role.ANALYST);
        int page = filter != null && filter.page() != null && filter.page() >= 0 ? filter.page() : 0;
        int size = filter != null && filter.size() != null ? Math.min(Math.max(filter.size(), 1), 100) : 20;
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date", "id"));
        var result = recordRepository.findAll(RecordSpecifications.withFilter(filter), pageable);
        return new RecordConnection(
                result.getContent().stream().map(RecordView::from).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize(),
                result.hasNext(),
                result.hasPrevious());
    }

    public RecordView getRecord(Long id) {
        accessPolicy.requireAny(Role.ADMIN, Role.ANALYST);
        return RecordView.from(fetchActiveRecord(id));
    }

    @Transactional
    public RecordView createRecord(CreateRecordInput input) {
        var current = accessPolicy.requireAdmin();
        User actor = userRepository.findById(current.id()).orElseThrow();
        FinancialRecord record = new FinancialRecord();
        record.setAmount(input.amount());
        record.setType(input.type());
        record.setCategory(input.category().trim());
        record.setDate(parseDate(input.date(), "date"));
        record.setNotes(input.notes() == null ? null : input.notes().trim());
        record.setCreatedBy(actor);
        return RecordView.from(recordRepository.save(record));
    }

    @Transactional
    public RecordView updateRecord(Long id, UpdateRecordInput input) {
        accessPolicy.requireAdmin();
        FinancialRecord record = fetchActiveRecord(id);
        if (input.amount() != null) {
            record.setAmount(input.amount());
        }
        if (input.type() != null) {
            record.setType(input.type());
        }
        if (input.category() != null && !input.category().isBlank()) {
            record.setCategory(input.category().trim());
        }
        if (input.date() != null) {
            record.setDate(parseDate(input.date(), "date"));
        }
        if (input.notes() != null) {
            record.setNotes(input.notes().trim());
        }
        return RecordView.from(recordRepository.save(record));
    }

    @Transactional
    public boolean softDeleteRecord(Long id) {
        var current = accessPolicy.requireAdmin();
        FinancialRecord record = fetchActiveRecord(id);
        User actor = userRepository.findById(current.id()).orElseThrow();
        record.setDeleted(true);
        record.setDeletedAt(OffsetDateTime.now());
        record.setDeletedBy(actor);
        recordRepository.save(record);
        return true;
    }

    private FinancialRecord fetchActiveRecord(Long id) {
        return recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new AppException("Record not found", ErrorType.NOT_FOUND));
    }

    private LocalDate parseDate(String value, String fieldName) {
        try {
            return LocalDate.parse(value);
        } catch (Exception ex) {
            throw new AppException("Invalid date for " + fieldName + ". Expected YYYY-MM-DD", ErrorType.BAD_REQUEST);
        }
    }
}
