package com.ark.investmentmanagement.web.dto;

import java.math.BigDecimal;

public record TransactionTypeBreakdown(
        BigDecimal contributions,
        BigDecimal interestIncome,
        BigDecimal distributions,
        BigDecimal generalExpenses,
        BigDecimal managementFees,
        BigDecimal totalCredits,
        BigDecimal totalDebits,
        BigDecimal netValue
) {}
