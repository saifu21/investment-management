package com.ark.investmentmanagement.web.dto;

import com.ark.investmentmanagement.domain.Investor;

import java.time.Instant;
import java.util.UUID;

public record InvestorResponse(
        UUID id,
        UUID tenantId,
        String name,
        String email,
        Instant createdAt,
        Instant updatedAt
) {
    public static InvestorResponse from(Investor investor) {
        return new InvestorResponse(
                investor.getId(),
                investor.getTenantId(),
                investor.getName(),
                investor.getEmail(),
                investor.getCreatedAt(),
                investor.getUpdatedAt()
        );
    }
}
