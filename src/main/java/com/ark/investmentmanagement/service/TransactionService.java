package com.ark.investmentmanagement.service;

import com.ark.investmentmanagement.domain.Fund;
import com.ark.investmentmanagement.domain.Investor;
import com.ark.investmentmanagement.domain.Transaction;
import com.ark.investmentmanagement.domain.TransactionType;
import com.ark.investmentmanagement.exception.ResourceNotFoundException;
import com.ark.investmentmanagement.repository.TransactionRepository;
import com.ark.investmentmanagement.web.dto.TransactionRequest;
import com.ark.investmentmanagement.web.dto.TransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final FundService fundService;
    private final InvestorService investorService;

    public TransactionService(
            TransactionRepository transactionRepository,
            FundService fundService,
            InvestorService investorService) {
        this.transactionRepository = transactionRepository;
        this.fundService = fundService;
        this.investorService = investorService;
    }

    @Transactional
    public TransactionResponse create(UUID tenantId, TransactionRequest request) {
        Fund fund = fundService.findFundOrThrow(tenantId, request.fundId());
        Investor investor = investorService.findInvestorOrThrow(tenantId, request.investorId());

        Transaction tx = new Transaction();
        tx.setTenantId(tenantId);
        tx.setFund(fund);
        tx.setInvestor(investor);
        tx.setTransactionDate(request.transactionDate());
        tx.setAmount(normalizeAmount(request.amount()));
        tx.setType(request.type());
        tx.setDirection(request.type().getDirection());
        tx.setMemo(request.memo());

        return TransactionResponse.from(transactionRepository.save(tx));
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> search(
            UUID tenantId,
            UUID fundId,
            UUID investorId,
            TransactionType type,
            LocalDate fromDate,
            LocalDate toDate,
            Pageable pageable) {
        return transactionRepository.searchTransactions(
                tenantId, fundId, investorId, type, fromDate, toDate, pageable
        ).map(TransactionResponse::from);
    }

    @Transactional(readOnly = true)
    public TransactionResponse get(UUID tenantId, UUID transactionId) {
        return TransactionResponse.from(findTransactionOrThrow(tenantId, transactionId));
    }

    @Transactional
    public TransactionResponse update(UUID tenantId, UUID transactionId, TransactionRequest request) {
        Transaction tx = findTransactionOrThrow(tenantId, transactionId);
        Fund fund = fundService.findFundOrThrow(tenantId, request.fundId());
        Investor investor = investorService.findInvestorOrThrow(tenantId, request.investorId());

        tx.setFund(fund);
        tx.setInvestor(investor);
        tx.setTransactionDate(request.transactionDate());
        tx.setAmount(normalizeAmount(request.amount()));
        tx.setType(request.type());
        tx.setDirection(request.type().getDirection());
        tx.setMemo(request.memo());

        return TransactionResponse.from(transactionRepository.save(tx));
    }

    @Transactional
    public void delete(UUID tenantId, UUID transactionId) {
        Transaction tx = findTransactionOrThrow(tenantId, transactionId);
        transactionRepository.delete(tx);
    }

    private Transaction findTransactionOrThrow(UUID tenantId, UUID transactionId) {
        return transactionRepository.findByIdAndTenantId(transactionId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionId));
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero");
        }
        return amount.setScale(4, RoundingMode.HALF_UP);
    }
}
