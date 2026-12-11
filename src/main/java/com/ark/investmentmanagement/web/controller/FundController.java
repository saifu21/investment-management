package com.ark.investmentmanagement.web.controller;

import com.ark.investmentmanagement.config.TenantResolver;
import com.ark.investmentmanagement.service.FundService;
import com.ark.investmentmanagement.web.dto.FundRequest;
import com.ark.investmentmanagement.web.dto.FundResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/funds")
public class FundController {

    private final FundService fundService;
    private final TenantResolver tenantResolver;

    public FundController(FundService fundService, TenantResolver tenantResolver) {
        this.fundService = fundService;
        this.tenantResolver = tenantResolver;
    }

    @PostMapping
    public ResponseEntity<FundResponse> create(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @Valid @RequestBody FundRequest request) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(fundService.create(tenantId, request));
    }

    @GetMapping
    public Page<FundResponse> list(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return fundService.list(tenantId, pageable);
    }

    @GetMapping("/{fundId}")
    public FundResponse get(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID fundId) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return fundService.get(tenantId, fundId);
    }

    @PutMapping("/{fundId}")
    public FundResponse update(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID fundId,
            @Valid @RequestBody FundRequest request) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return fundService.update(tenantId, fundId, request);
    }

    @DeleteMapping("/{fundId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID fundId) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        fundService.delete(tenantId, fundId);
    }
}
