package com.ark.investmentmanagement.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record FundReportResponse(
        UUID fundId,
        String fundName,
        String fundCode,
        String currency,
        LocalDate asOfDate,
        long totalTransactions,
        int activeInvestorCount,
        TransactionTypeBreakdown totals,
        List<FundInvestorSummary> investors
) {
    public record OverviewItem(
            UUID fundId,
            String fundName,
            String fundCode,
            String currency,
            long totalTransactions,
            int activeInvestorCount,
            BigDecimal totalCredits,
            BigDecimal totalDebits,
            BigDecimal netAssetValue
    ) {}
}
