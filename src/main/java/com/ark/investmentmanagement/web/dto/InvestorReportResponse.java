package com.ark.investmentmanagement.web.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record InvestorReportResponse(
        UUID investorId,
        String investorName,
        String investorEmail,
        LocalDate asOfDate,
        long totalTransactions,
        int activeFundCount,
        TransactionTypeBreakdown totals,
        List<InvestorFundSummary> funds
) {}
