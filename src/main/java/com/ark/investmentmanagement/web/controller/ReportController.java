package com.ark.investmentmanagement.web.controller;

import com.ark.investmentmanagement.config.TenantResolver;
import com.ark.investmentmanagement.service.ReportingService;
import com.ark.investmentmanagement.web.dto.FundReportResponse;
import com.ark.investmentmanagement.web.dto.InvestorReportResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportingService reportingService;
    private final TenantResolver tenantResolver;

    public ReportController(ReportingService reportingService, TenantResolver tenantResolver) {
        this.reportingService = reportingService;
        this.tenantResolver = tenantResolver;
    }

    @GetMapping("/funds/{fundId}")
    public FundReportResponse getFundReport(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID fundId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOf) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return reportingService.getFundReport(tenantId, fundId, asOf);
    }

    @GetMapping("/funds")
    public List<FundReportResponse.OverviewItem> getAllFundsOverview(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOf) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return reportingService.getAllFundsOverview(tenantId, asOf);
    }

    @GetMapping("/investors/{investorId}")
    public InvestorReportResponse getInvestorReport(
            @RequestHeader(TenantResolver.TENANT_HEADER) String rawTenantId,
            @PathVariable UUID investorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOf) {
        UUID tenantId = tenantResolver.resolveTenantId(rawTenantId);
        return reportingService.getInvestorReport(tenantId, investorId, asOf);
    }
}
