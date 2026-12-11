package com.ark.investmentmanagement.web.controller;

import com.ark.investmentmanagement.config.TenantResolver;
import com.ark.investmentmanagement.service.InvestorService;
import com.ark.investmentmanagement.web.dto.InvestorRequest;
import com.ark.investmentmanagement.web.dto.InvestorResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/investors")
public class InvestorController {

    private final InvestorService investorService;
    private final TenantResolver tenantResolver;

    public InvestorController(InvestorService investorService, TenantResolver tenantResolver) {
        this.investorService = investorService;
        this.tenantResolver = tenantResolver;
    }

    @PostMapping
    public ResponseEntity<InvestorResponse> create(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @Valid @RequestBody InvestorRequest request) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(investorService.create(tenantId, request));
    }

    @GetMapping
    public Page<InvestorResponse> list(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return investorService.list(tenantId, pageable);
    }

    @GetMapping("/{investorId}")
    public InvestorResponse get(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID investorId) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return investorService.get(tenantId, investorId);
    }

    @PutMapping("/{investorId}")
    public InvestorResponse update(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID investorId,
            @Valid @RequestBody InvestorRequest request) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return investorService.update(tenantId, investorId, request);
    }

    @DeleteMapping("/{investorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID investorId) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        investorService.delete(tenantId, investorId);
    }
}
