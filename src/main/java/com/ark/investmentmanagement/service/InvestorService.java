package com.ark.investmentmanagement.service;

import com.ark.investmentmanagement.domain.Investor;
import com.ark.investmentmanagement.exception.ConflictException;
import com.ark.investmentmanagement.exception.ResourceNotFoundException;
import com.ark.investmentmanagement.repository.InvestorRepository;
import com.ark.investmentmanagement.repository.TransactionRepository;
import com.ark.investmentmanagement.web.dto.InvestorRequest;
import com.ark.investmentmanagement.web.dto.InvestorResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class InvestorService {

    private final InvestorRepository investorRepository;
    private final TransactionRepository transactionRepository;

    public InvestorService(InvestorRepository investorRepository, TransactionRepository transactionRepository) {
        this.investorRepository = investorRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public InvestorResponse create(UUID tenantId, InvestorRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (investorRepository.existsByTenantIdAndEmailIgnoreCase(tenantId, normalizedEmail)) {
            throw new ConflictException("Investor with email '" + normalizedEmail + "' already exists for this tenant");
        }

        Investor investor = new Investor();
        investor.setTenantId(tenantId);
        investor.setName(request.name().trim());
        investor.setEmail(normalizedEmail);

        return InvestorResponse.from(investorRepository.save(investor));
    }

    @Transactional(readOnly = true)
    public Page<InvestorResponse> list(UUID tenantId, Pageable pageable) {
        return investorRepository.findAllByTenantId(tenantId, pageable).map(InvestorResponse::from);
    }

    @Transactional(readOnly = true)
    public InvestorResponse get(UUID tenantId, UUID investorId) {
        return InvestorResponse.from(findInvestorOrThrow(tenantId, investorId));
    }

    @Transactional
    public InvestorResponse update(UUID tenantId, UUID investorId, InvestorRequest request) {
        Investor investor = findInvestorOrThrow(tenantId, investorId);
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        if (investorRepository.existsByTenantIdAndEmailIgnoreCaseAndIdNot(tenantId, normalizedEmail, investorId)) {
            throw new ConflictException("Investor with email '" + normalizedEmail + "' already exists for this tenant");
        }

        investor.setName(request.name().trim());
        investor.setEmail(normalizedEmail);

        return InvestorResponse.from(investorRepository.save(investor));
    }

    @Transactional
    public void delete(UUID tenantId, UUID investorId) {
        Investor investor = findInvestorOrThrow(tenantId, investorId);
        if (transactionRepository.existsByTenantIdAndInvestorId(tenantId, investorId)) {
            throw new ConflictException("Cannot delete investor with existing transactions");
        }
        investorRepository.delete(investor);
    }

    public Investor findInvestorOrThrow(UUID tenantId, UUID investorId) {
        return investorRepository.findByIdAndTenantId(investorId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Investor not found: " + investorId));
    }
}
