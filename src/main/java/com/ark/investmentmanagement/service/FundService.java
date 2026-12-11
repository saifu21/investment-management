package com.ark.investmentmanagement.service;

import com.ark.investmentmanagement.domain.Fund;
import com.ark.investmentmanagement.exception.ConflictException;
import com.ark.investmentmanagement.exception.ResourceNotFoundException;
import com.ark.investmentmanagement.repository.FundRepository;
import com.ark.investmentmanagement.repository.TransactionRepository;
import com.ark.investmentmanagement.web.dto.FundRequest;
import com.ark.investmentmanagement.web.dto.FundResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class FundService {

    private final FundRepository fundRepository;
    private final TransactionRepository transactionRepository;

    public FundService(FundRepository fundRepository, TransactionRepository transactionRepository) {
        this.fundRepository = fundRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public FundResponse create(UUID tenantId, FundRequest request) {
        String normalizedCode = request.code().trim().toUpperCase(Locale.ROOT);
        if (fundRepository.existsByTenantIdAndCodeIgnoreCase(tenantId, normalizedCode)) {
            throw new ConflictException("Fund with code '" + normalizedCode + "' already exists for this tenant");
        }

        Fund fund = new Fund();
        fund.setTenantId(tenantId);
        fund.setName(request.name().trim());
        fund.setCode(normalizedCode);
        fund.setCurrency(normalizeCurrency(request.currency()));

        return FundResponse.from(fundRepository.save(fund));
    }

    @Transactional(readOnly = true)
    public Page<FundResponse> list(UUID tenantId, Pageable pageable) {
        return fundRepository.findAllByTenantId(tenantId, pageable).map(FundResponse::from);
    }

    @Transactional(readOnly = true)
    public FundResponse get(UUID tenantId, UUID fundId) {
        return FundResponse.from(findFundOrThrow(tenantId, fundId));
    }

    @Transactional
    public FundResponse update(UUID tenantId, UUID fundId, FundRequest request) {
        Fund fund = findFundOrThrow(tenantId, fundId);
        String normalizedCode = request.code().trim().toUpperCase(Locale.ROOT);

        if (fundRepository.existsByTenantIdAndCodeIgnoreCaseAndIdNot(tenantId, normalizedCode, fundId)) {
            throw new ConflictException("Fund with code '" + normalizedCode + "' already exists for this tenant");
        }

        fund.setName(request.name().trim());
        fund.setCode(normalizedCode);
        fund.setCurrency(normalizeCurrency(request.currency()));

        return FundResponse.from(fundRepository.save(fund));
    }

    @Transactional
    public void delete(UUID tenantId, UUID fundId) {
        Fund fund = findFundOrThrow(tenantId, fundId);
        if (transactionRepository.existsByTenantIdAndFundId(tenantId, fundId)) {
            throw new ConflictException("Cannot delete fund with existing transactions");
        }
        fundRepository.delete(fund);
    }

    public Fund findFundOrThrow(UUID tenantId, UUID fundId) {
        return fundRepository.findByIdAndTenantId(fundId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Fund not found: " + fundId));
    }

    private String normalizeCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            return "USD";
        }
        return currency.trim().toUpperCase(Locale.ROOT);
    }
}
