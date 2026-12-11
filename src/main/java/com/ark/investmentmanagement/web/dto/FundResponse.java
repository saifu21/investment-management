package com.ark.investmentmanagement.web.dto;

import com.ark.investmentmanagement.domain.Fund;

import java.time.Instant;
import java.util.UUID;

public record FundResponse(
        UUID id,
        UUID tenantId,
        String name,
        String code,
        String currency,
        Instant createdAt,
        Instant updatedAt
) {
    public static FundResponse from(Fund fund) {
        return new FundResponse(
                fund.getId(),
                fund.getTenantId(),
                fund.getName(),
                fund.getCode(),
                fund.getCurrency(),
                fund.getCreatedAt(),
                fund.getUpdatedAt()
        );
    }
}
