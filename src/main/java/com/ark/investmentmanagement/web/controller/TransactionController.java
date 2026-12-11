package com.ark.investmentmanagement.web.controller;

import com.ark.investmentmanagement.config.TenantResolver;
import com.ark.investmentmanagement.domain.TransactionType;
import com.ark.investmentmanagement.service.TransactionService;
import com.ark.investmentmanagement.web.dto.TransactionRequest;
import com.ark.investmentmanagement.web.dto.TransactionResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final TenantResolver tenantResolver;

    public TransactionController(TransactionService transactionService, TenantResolver tenantResolver) {
        this.transactionService = transactionService;
        this.tenantResolver = tenantResolver;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> create(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @Valid @RequestBody TransactionRequest request) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.create(tenantId, request));
    }

    @GetMapping
    public Page<TransactionResponse> search(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @RequestParam(required = false) UUID fundId,
            @RequestParam(required = false) UUID investorId,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @PageableDefault(size = 20, sort = "transactionDate", direction = Sort.Direction.DESC) Pageable pageable) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return transactionService.search(tenantId, fundId, investorId, type, fromDate, toDate, pageable);
    }

    @GetMapping("/{transactionId}")
    public TransactionResponse get(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID transactionId) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return transactionService.get(tenantId, transactionId);
    }

    @PutMapping("/{transactionId}")
    public TransactionResponse update(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID transactionId,
            @Valid @RequestBody TransactionRequest request) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return transactionService.update(tenantId, transactionId, request);
    }

    @DeleteMapping("/{transactionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID transactionId) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        transactionService.delete(tenantId, transactionId);
    }
}
