package com.ark.investmentmanagement.config;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TenantResolver {

    public static final String TENANT_HEADER = "X-Tenant-Id";

    public UUID resolveTenantId(String rawTenantId) {
        if (rawTenantId == null || rawTenantId.isBlank()) {
            throw new IllegalArgumentException("Missing required header: " + TENANT_HEADER);
        }
        try {
            return UUID.fromString(rawTenantId.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid UUID format in header: " + TENANT_HEADER);
        }
    }
}
