package com.ark.investmentmanagement.web.dto;

import com.ark.investmentmanagement.domain.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionRequest(
        @NotNull(message = "Fund ID is required")
        UUID fundId,

        @NotNull(message = "Investor ID is required")
        UUID investorId,

        @NotNull(message = "Transaction date is required")
        LocalDate transactionDate,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.0001", inclusive = true, message = "Amount must be greater than zero")
        @Digits(integer = 15, fraction = 4, message = "Amount supports up to 15 integer and 4 decimal digits")
        BigDecimal amount,

        @NotNull(message = "Transaction type is required")
        TransactionType type,

        @Size(max = 500, message = "Memo must be 500 characters or fewer")
        String memo
) {}
