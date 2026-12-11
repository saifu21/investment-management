package com.ark.investmentmanagement.repository;

import com.ark.investmentmanagement.domain.Transaction;
import com.ark.investmentmanagement.domain.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByIdAndTenantId(UUID id, UUID tenantId);

    boolean existsByTenantIdAndFundId(UUID tenantId, UUID fundId);

    boolean existsByTenantIdAndInvestorId(UUID tenantId, UUID investorId);

    @Query("""
            SELECT t FROM Transaction t
            JOIN FETCH t.fund f
            JOIN FETCH t.investor i
            WHERE t.tenantId = :tenantId
              AND (:fundId IS NULL OR f.id = :fundId)
              AND (:investorId IS NULL OR i.id = :investorId)
              AND (:type IS NULL OR t.type = :type)
              AND (:fromDate IS NULL OR t.transactionDate >= :fromDate)
              AND (:toDate IS NULL OR t.transactionDate <= :toDate)
            """)
    Page<Transaction> searchTransactions(
            @Param("tenantId") UUID tenantId,
            @Param("fundId") UUID fundId,
            @Param("investorId") UUID investorId,
            @Param("type") TransactionType type,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );

    @Query("""
            SELECT t FROM Transaction t
            JOIN FETCH t.fund f
            JOIN FETCH t.investor i
            WHERE t.tenantId = :tenantId
              AND f.id = :fundId
              AND t.transactionDate <= :asOfDate
            ORDER BY t.transactionDate ASC, t.createdAt ASC
            """)
    List<Transaction> findAllForFundAsOf(
            @Param("tenantId") UUID tenantId,
            @Param("fundId") UUID fundId,
            @Param("asOfDate") LocalDate asOfDate
    );

    @Query("""
            SELECT t FROM Transaction t
            JOIN FETCH t.fund f
            JOIN FETCH t.investor i
            WHERE t.tenantId = :tenantId
              AND i.id = :investorId
              AND t.transactionDate <= :asOfDate
            ORDER BY t.transactionDate ASC, t.createdAt ASC
            """)
    List<Transaction> findAllForInvestorAsOf(
            @Param("tenantId") UUID tenantId,
            @Param("investorId") UUID investorId,
            @Param("asOfDate") LocalDate asOfDate
    );

    @Query("""
            SELECT t FROM Transaction t
            JOIN FETCH t.fund f
            JOIN FETCH t.investor i
            WHERE t.tenantId = :tenantId
              AND t.transactionDate <= :asOfDate
            ORDER BY t.transactionDate ASC, t.createdAt ASC
            """)
    List<Transaction> findAllForTenantAsOf(
            @Param("tenantId") UUID tenantId,
            @Param("asOfDate") LocalDate asOfDate
    );
}
