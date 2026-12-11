package com.ark.investmentmanagement.web.dto;

import java.util.UUID;

public record InvestorFundSummary(
        UUID fundId,
        String fundName,
        String fundCode,
        String currency,
        long transactionCount,
        TransactionTypeBreakdown breakdown
) {}
