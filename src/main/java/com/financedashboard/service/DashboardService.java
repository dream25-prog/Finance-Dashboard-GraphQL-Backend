package com.financedashboard.service;

import com.financedashboard.graphql.model.output.CategoryTotalView;
import com.financedashboard.graphql.model.output.DashboardSummaryView;
import com.financedashboard.graphql.model.output.RecordView;
import com.financedashboard.graphql.model.output.TrendPointView;
import com.financedashboard.domain.FinancialRecord;
import com.financedashboard.domain.RecordType;
import com.financedashboard.domain.Role;
import com.financedashboard.repository.FinancialRecordRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
    private final FinancialRecordRepository recordRepository;
    private final AccessPolicy accessPolicy;

    public DashboardService(FinancialRecordRepository recordRepository, AccessPolicy accessPolicy) {
        this.recordRepository = recordRepository;
        this.accessPolicy = accessPolicy;
    }

    public DashboardSummaryView summary() {
        accessPolicy.requireAny(Role.ADMIN, Role.ANALYST, Role.VIEWER);
        List<FinancialRecord> records = recordRepository.findAll(Sort.by(Sort.Direction.DESC, "date", "id")).stream()
                .filter(record -> !record.isDeleted())
                .toList();

        BigDecimal totalIncome = sumByType(records, RecordType.INCOME);
        BigDecimal totalExpenses = sumByType(records, RecordType.EXPENSE);

        Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
        for (FinancialRecord record : records) {
            String key = record.getType().name() + ":" + record.getCategory();
            categoryTotals.merge(key, record.getAmount(), BigDecimal::add);
        }

        Map<LocalDate, BigDecimal> trends = new LinkedHashMap<>();
        records.stream()
                .sorted(Comparator.comparing(FinancialRecord::getDate))
                .forEach(record -> {
                    LocalDate monthStart = record.getDate().withDayOfMonth(1);
                    BigDecimal delta = record.getType() == RecordType.INCOME
                            ? record.getAmount()
                            : record.getAmount().negate();
                    trends.merge(monthStart, delta, BigDecimal::add);
                });

        return new DashboardSummaryView(
                totalIncome,
                totalExpenses,
                totalIncome.subtract(totalExpenses),
                records.size(),
                categoryTotals.entrySet().stream().map(entry -> new CategoryTotalView(entry.getKey(), entry.getValue())).toList(),
                trends.entrySet().stream().map(entry -> new TrendPointView(entry.getKey().toString(), entry.getValue())).toList(),
                records.stream().limit(5).map(RecordView::from).toList());
    }

    private BigDecimal sumByType(List<FinancialRecord> records, RecordType type) {
        return records.stream()
                .filter(record -> record.getType() == type)
                .map(FinancialRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
