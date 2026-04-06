package com.financedashboard.graphql.model.output;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryView(
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal netBalance,
        long recordCount,
        List<CategoryTotalView> categoryTotals,
        List<TrendPointView> monthlyTrends,
        List<RecordView> recentActivity) {
}
