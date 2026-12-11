package com.ark.investmentmanagement.service;

import com.ark.investmentmanagement.domain.Fund;
import com.ark.investmentmanagement.domain.Investor;
import com.ark.investmentmanagement.domain.Transaction;
import com.ark.investmentmanagement.repository.FundRepository;
import com.ark.investmentmanagement.repository.TransactionRepository;
import com.ark.investmentmanagement.web.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportingService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final FundService fundService;
    private final InvestorService investorService;
    private final FundRepository fundRepository;
    private final TransactionRepository transactionRepository;

    public ReportingService(
            FundService fundService,
            InvestorService investorService,
            FundRepository fundRepository,
            TransactionRepository transactionRepository) {
        this.fundService = fundService;
        this.investorService = investorService;
        this.fundRepository = fundRepository;
        this.transactionRepository = transactionRepository;
    }

    public FundReportResponse getFundReport(UUID tenantId, UUID fundId, LocalDate asOfDate) {
        LocalDate effectiveDate = asOfDate != null ? asOfDate : LocalDate.now();
        Fund fund = fundService.findFundOrThrow(tenantId, fundId);
        List<Transaction> transactions = transactionRepository.findAllForFundAsOf(tenantId, fundId, effectiveDate);

        TransactionTypeBreakdown fundTotals = summarize(transactions);
        BigDecimal fundNav = fundTotals.netValue();

        Map<UUID, List<Transaction>> byInvestor = transactions.stream()
                .collect(Collectors.groupingBy(
                        tx -> tx.getInvestor().getId(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<FundInvestorSummary> investorSummaries = byInvestor.values().stream()
                .map(investorTxs -> {
                    Investor investor = investorTxs.getFirst().getInvestor();
                    TransactionTypeBreakdown breakdown = summarize(investorTxs);
                    BigDecimal sharePercent = calculateSharePercent(breakdown.netValue(), fundNav);
                    return new FundInvestorSummary(
                            investor.getId(),
                            investor.getName(),
                            investor.getEmail(),
                            investorTxs.size(),
                            breakdown,
                            sharePercent
                    );
                })
                .sorted(Comparator.comparing(FundInvestorSummary::investorName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        return new FundReportResponse(
                fund.getId(),
                fund.getName(),
                fund.getCode(),
                fund.getCurrency(),
                effectiveDate,
                transactions.size(),
                investorSummaries.size(),
                fundTotals,
                investorSummaries
        );
    }

    public List<FundReportResponse.OverviewItem> getAllFundsOverview(UUID tenantId, LocalDate asOfDate) {
        LocalDate effectiveDate = asOfDate != null ? asOfDate : LocalDate.now();
        List<Fund> funds = fundRepository.findAllByTenantId(tenantId);
        List<Transaction> allTransactions = transactionRepository.findAllForTenantAsOf(tenantId, effectiveDate);

        Map<UUID, List<Transaction>> byFund = allTransactions.stream()
                .collect(Collectors.groupingBy(tx -> tx.getFund().getId()));

        return funds.stream()
                .sorted(Comparator.comparing(Fund::getName, String.CASE_INSENSITIVE_ORDER))
                .map(fund -> {
                    List<Transaction> fundTxs = byFund.getOrDefault(fund.getId(), List.of());
                    TransactionTypeBreakdown totals = summarize(fundTxs);
                    int activeInvestors = (int) fundTxs.stream()
                            .map(tx -> tx.getInvestor().getId())
                            .distinct()
                            .count();

                    return new FundReportResponse.OverviewItem(
                            fund.getId(),
                            fund.getName(),
                            fund.getCode(),
                            fund.getCurrency(),
                            fundTxs.size(),
                            activeInvestors,
                            totals.totalCredits(),
                            totals.totalDebits(),
                            totals.netValue()
                    );
                })
                .toList();
    }

    public InvestorReportResponse getInvestorReport(UUID tenantId, UUID investorId, LocalDate asOfDate) {
        LocalDate effectiveDate = asOfDate != null ? asOfDate : LocalDate.now();
        Investor investor = investorService.findInvestorOrThrow(tenantId, investorId);
        List<Transaction> transactions = transactionRepository.findAllForInvestorAsOf(tenantId, investorId, effectiveDate);

        TransactionTypeBreakdown investorTotals = summarize(transactions);

        Map<UUID, List<Transaction>> byFund = transactions.stream()
                .collect(Collectors.groupingBy(
                        tx -> tx.getFund().getId(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<InvestorFundSummary> fundSummaries = byFund.values().stream()
                .map(fundTxs -> {
                    Fund fund = fundTxs.getFirst().getFund();
                    TransactionTypeBreakdown breakdown = summarize(fundTxs);
                    return new InvestorFundSummary(
                            fund.getId(),
                            fund.getName(),
                            fund.getCode(),
                            fund.getCurrency(),
                            fundTxs.size(),
                            breakdown
                    );
                })
                .sorted(Comparator.comparing(InvestorFundSummary::fundName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        return new InvestorReportResponse(
                investor.getId(),
                investor.getName(),
                investor.getEmail(),
                effectiveDate,
                transactions.size(),
                fundSummaries.size(),
                investorTotals,
                fundSummaries
        );
    }

    private TransactionTypeBreakdown summarize(List<Transaction> transactions) {
        BigDecimal contributions = ZERO;
        BigDecimal interestIncome = ZERO;
        BigDecimal distributions = ZERO;
        BigDecimal generalExpenses = ZERO;
        BigDecimal managementFees = ZERO;

        for (Transaction tx : transactions) {
            BigDecimal amt = tx.getAmount();
            switch (tx.getType()) {
                case CONTRIBUTION -> contributions = contributions.add(amt);
                case INTEREST_INCOME -> interestIncome = interestIncome.add(amt);
                case DISTRIBUTION -> distributions = distributions.add(amt);
                case GENERAL_EXPENSE -> generalExpenses = generalExpenses.add(amt);
                case MANAGEMENT_FEE -> managementFees = managementFees.add(amt);
            }
        }

        BigDecimal totalCredits = contributions.add(interestIncome);
        BigDecimal totalDebits = distributions.add(generalExpenses).add(managementFees);
        BigDecimal netValue = totalCredits.subtract(totalDebits);

        return new TransactionTypeBreakdown(
                contributions,
                interestIncome,
                distributions,
                generalExpenses,
                managementFees,
                totalCredits,
                totalDebits,
                netValue
        );
    }

    private BigDecimal calculateSharePercent(BigDecimal investorNet, BigDecimal fundNav) {
        if (fundNav.compareTo(BigDecimal.ZERO) <= 0 || investorNet.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return investorNet
                .multiply(HUNDRED)
                .divide(fundNav, 2, RoundingMode.HALF_UP);
    }
}
