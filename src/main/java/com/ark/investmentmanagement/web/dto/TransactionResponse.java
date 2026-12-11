package com.ark.investmentmanagement.web.dto;

import com.ark.investmentmanagement.domain.EntryDirection;
import com.ark.investmentmanagement.domain.Transaction;
import com.ark.investmentmanagement.domain.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID tenantId,
        UUID fundId,
        String fundName,
        UUID investorId,
        String investorName,
        LocalDate transactionDate,
        BigDecimal amount,
        BigDecimal signedEffect,
        TransactionType type,
        EntryDirection direction,
        String memo,
        Instant createdAt,
        Instant updatedAt
) {
    public static TransactionResponse from(Transaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getTenantId(),
                tx.getFund().getId(),
                tx.getFund().getName(),
                tx.getInvestor().getId(),
                tx.getInvestor().getName(),
                tx.getTransactionDate(),
                tx.getAmount(),
                tx.getType().applyEffect(tx.getAmount()),
                tx.getType(),
                tx.getDirection(),
                tx.getMemo(),
                tx.getCreatedAt(),
                tx.getUpdatedAt()
        );
    }
}
