package com.ark.investmentmanagement.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record FundInvestorSummary(
        UUID investorId,
        String investorName,
        String investorEmail,
        long transactionCount,
        TransactionTypeBreakdown breakdown,
        BigDecimal ownershipSharePercent
) {}
